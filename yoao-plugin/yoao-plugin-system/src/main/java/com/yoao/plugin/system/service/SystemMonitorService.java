package com.yoao.plugin.system.service;

import com.sun.management.OperatingSystemMXBean;
import com.yoao.boot.datasource.DataSourceContextHolder;
import com.yoao.boot.datasource.DynamicDataSourceProperties;
import com.yoao.plugin.system.vo.SystemMonitorView;
import com.yoao.plugin.system.vo.SystemMonitorView.ComponentStatus;
import com.yoao.plugin.system.vo.SystemMonitorView.CpuInfo;
import com.yoao.plugin.system.vo.SystemMonitorView.DatabaseStatus;
import com.yoao.plugin.system.vo.SystemMonitorView.DiskInfo;
import com.yoao.plugin.system.vo.SystemMonitorView.HostInfo;
import com.yoao.plugin.system.vo.SystemMonitorView.JvmInfo;
import com.yoao.plugin.system.vo.SystemMonitorView.MemoryInfo;
import com.yoao.plugin.system.vo.SystemMonitorView.Summary;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.lang.management.RuntimeMXBean;
import java.lang.management.ThreadMXBean;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;
import org.springframework.stereotype.Service;

/**
 * systemmonitor服务。
 */
@Service
public class SystemMonitorService {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        .withZone(ZoneId.systemDefault());
    private static final int COMMAND_TIMEOUT_SECONDS = 6;
    private static final String DOCKER_DELIMITER = "||";

    private final DataSource dataSource;
    private final DynamicDataSourceProperties dynamicDataSourceProperties;

    public SystemMonitorService(DataSource dataSource,
                                DynamicDataSourceProperties dynamicDataSourceProperties) {
        this.dataSource = dataSource;
        this.dynamicDataSourceProperties = dynamicDataSourceProperties;
    }

    /**
     * 获取概览数据。
     */
    public SystemMonitorView overview() {
        RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();
        OperatingSystemMXBean operatingSystemMXBean = resolveOperatingSystemMxBean();

        SystemMonitorView view = new SystemMonitorView();
        view.setGeneratedAt(TIME_FORMATTER.format(Instant.now()));
        view.setHost(buildHostInfo(operatingSystemMXBean));
        view.setCpu(buildCpuInfo(operatingSystemMXBean));
        view.setMemory(buildMemoryInfo(operatingSystemMXBean));
        view.setJvm(buildJvmInfo(runtimeMXBean));
        view.setDisks(buildDiskInfos());
        view.setDatabases(buildDatabaseStatuses());
        view.setComponents(buildDockerComponentStatuses());
        view.setSummary(buildSummary(view, runtimeMXBean));
        return view;
    }

    /**
     * 构建主机info。
     */
    private HostInfo buildHostInfo(OperatingSystemMXBean operatingSystemMXBean) {
        HostInfo hostInfo = new HostInfo();
        try {
            hostInfo.setHostName(InetAddress.getLocalHost().getHostName());
        } catch (Exception ex) {
            hostInfo.setHostName("unknown");
        }
        hostInfo.setOsName(System.getProperty("os.name", ""));
        hostInfo.setOsArch(System.getProperty("os.arch", ""));
        hostInfo.setOsVersion(System.getProperty("os.version", ""));
        hostInfo.setJavaVersion(System.getProperty("java.version", ""));
        hostInfo.setProcessors(operatingSystemMXBean == null ? Runtime.getRuntime().availableProcessors() : operatingSystemMXBean.getAvailableProcessors());
        hostInfo.setIpAddresses(resolveIpAddresses());
        return hostInfo;
    }

    /**
     * 构建CPUinfo。
     */
    private CpuInfo buildCpuInfo(OperatingSystemMXBean operatingSystemMXBean) {
        CpuInfo cpuInfo = new CpuInfo();
        if (operatingSystemMXBean == null) {
            return cpuInfo;
        }
        cpuInfo.setSystemUsagePercent(normalizePercent(operatingSystemMXBean.getSystemCpuLoad()));
        cpuInfo.setProcessUsagePercent(normalizePercent(operatingSystemMXBean.getProcessCpuLoad()));
        cpuInfo.setLoadAverage(roundDouble(operatingSystemMXBean.getSystemLoadAverage()));
        return cpuInfo;
    }

    /**
     * 构建记忆info。
     */
    private MemoryInfo buildMemoryInfo(OperatingSystemMXBean operatingSystemMXBean) {
        MemoryInfo memoryInfo = new MemoryInfo();
        if (operatingSystemMXBean == null) {
            return memoryInfo;
        }

        long totalPhysical = safeLong(operatingSystemMXBean.getTotalPhysicalMemorySize());
        long freePhysical = safeLong(operatingSystemMXBean.getFreePhysicalMemorySize());
        long usedPhysical = Math.max(totalPhysical - freePhysical, 0L);
        long totalSwap = safeLong(operatingSystemMXBean.getTotalSwapSpaceSize());
        long freeSwap = safeLong(operatingSystemMXBean.getFreeSwapSpaceSize());
        long usedSwap = Math.max(totalSwap - freeSwap, 0L);

        memoryInfo.setTotalPhysicalBytes(totalPhysical);
        memoryInfo.setFreePhysicalBytes(freePhysical);
        memoryInfo.setUsedPhysicalBytes(usedPhysical);
        memoryInfo.setUsedPercent(percentOf(usedPhysical, totalPhysical));
        memoryInfo.setTotalSwapBytes(totalSwap);
        memoryInfo.setUsedSwapBytes(usedSwap);
        memoryInfo.setSwapUsedPercent(percentOf(usedSwap, totalSwap));
        return memoryInfo;
    }

    /**
     * 构建jvminfo。
     */
    private JvmInfo buildJvmInfo(RuntimeMXBean runtimeMXBean) {
        MemoryMXBean memoryMXBean = ManagementFactory.getMemoryMXBean();
        ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
        MemoryUsage heap = memoryMXBean.getHeapMemoryUsage();
        MemoryUsage nonHeap = memoryMXBean.getNonHeapMemoryUsage();

        JvmInfo jvmInfo = new JvmInfo();
        jvmInfo.setHeapUsedBytes(safeLong(heap.getUsed()));
        jvmInfo.setHeapMaxBytes(safeLong(heap.getMax()));
        jvmInfo.setHeapUsagePercent(percentOf(heap.getUsed(), heap.getMax()));
        jvmInfo.setNonHeapUsedBytes(safeLong(nonHeap.getUsed()));
        jvmInfo.setNonHeapCommittedBytes(safeLong(nonHeap.getCommitted()));
        jvmInfo.setThreadCount(threadMXBean.getThreadCount());
        jvmInfo.setDaemonThreadCount(threadMXBean.getDaemonThreadCount());
        jvmInfo.setStartTime(TIME_FORMATTER.format(Instant.ofEpochMilli(runtimeMXBean.getStartTime())));
        jvmInfo.setUptimeSeconds(runtimeMXBean.getUptime() / 1000L);
        return jvmInfo;
    }

    /**
     * 构建磁盘infos。
     */
    private List<DiskInfo> buildDiskInfos() {
        List<DiskInfo> diskInfos = new ArrayList<DiskInfo>();
        File[] roots = File.listRoots();
        if (roots == null) {
            return diskInfos;
        }
        for (File root : roots) {
            long total = safeLong(root.getTotalSpace());
            if (total <= 0L) {
                continue;
            }
            long free = safeLong(root.getUsableSpace());
            long used = Math.max(total - free, 0L);
            DiskInfo diskInfo = new DiskInfo();
            diskInfo.setName(root.getPath());
            diskInfo.setPath(root.getAbsolutePath());
            diskInfo.setTotalBytes(total);
            diskInfo.setFreeBytes(free);
            diskInfo.setUsedBytes(used);
            diskInfo.setUsagePercent(percentOf(used, total));
            diskInfos.add(diskInfo);
        }
        return diskInfos;
    }

    /**
     * 构建数据库statuses。
     */
    private List<DatabaseStatus> buildDatabaseStatuses() {
        List<DatabaseStatus> databaseStatuses = new ArrayList<DatabaseStatus>();
        if (dynamicDataSourceProperties.getDatasource() == null) {
            return databaseStatuses;
        }
        for (String dataSourceName : dynamicDataSourceProperties.getDatasource().keySet()) {
            databaseStatuses.add(inspectDataSource(dataSourceName));
        }
        return databaseStatuses;
    }

    /**
     * 处理数据源。
     */
    private DatabaseStatus inspectDataSource(String dataSourceName) {
        DatabaseStatus status = new DatabaseStatus();
        status.setName(dataSourceName);
        long start = System.nanoTime();
        DataSourceContextHolder.push(dataSourceName);
        try {
            Connection connection = dataSource.getConnection();
            try {
                DatabaseMetaData metaData = connection.getMetaData();
                boolean valid = connection.isValid(2);
                status.setStatus(valid ? "UP" : "WARN");
                status.setMessage(valid ? "Connection OK" : "Connection validation failed");
                status.setJdbcUrl(nullSafe(metaData.getURL()));
                status.setDriverName(nullSafe(metaData.getDriverName()));
                status.setDatabaseProduct(nullSafe(metaData.getDatabaseProductName()));
                status.setDatabaseVersion(nullSafe(metaData.getDatabaseProductVersion()));
            } finally {
                connection.close();
            }
        } catch (Exception ex) {
            status.setStatus("DOWN");
            status.setMessage(trimMessage(ex));
        } finally {
            status.setLatencyMs((System.nanoTime() - start) / 1000000L);
            DataSourceContextHolder.poll();
        }
        status.setProcessMetricsMessage("Database process metrics are no longer shown in the Docker panel");
        return status;
    }

    /**
     * 构建docker组件statuses。
     */
    private List<ComponentStatus> buildDockerComponentStatuses() {
        DockerCommandResult psResult = executeCommand(
            "docker", "ps", "-a", "--no-trunc", "--format",
            "{{.ID}}||{{.Names}}||{{.Image}}||{{.State}}||{{.Status}}||{{.RunningFor}}||{{.Ports}}"
        );

        if (!psResult.isSuccess()) {
            return Collections.singletonList(buildDockerEngineStatus(psResult, "Docker CLI unavailable or daemon unreachable"));
        }

        List<ComponentStatus> components = parseDockerPs(psResult.getOutput());
        if (components.isEmpty()) {
            return Collections.singletonList(buildDockerEngineStatus(psResult, "Docker daemon reachable, but no containers were found"));
        }

        Map<String, DockerStatsSnapshot> statsMap = parseDockerStats();
        for (ComponentStatus component : components) {
            DockerStatsSnapshot snapshot = statsMap.get(component.getContainerId());
            if (snapshot != null) {
                applyDockerStats(component, snapshot);
            } else {
                component.setProcessMetricsMessage("Container stats unavailable");
            }
        }
        return components;
    }

    /**
     * 构建dockerengine状态。
     */
    private ComponentStatus buildDockerEngineStatus(DockerCommandResult result, String message) {
        ComponentStatus status = new ComponentStatus();
        status.setCode("docker-engine");
        status.setName("Docker Engine");
        status.setType("docker-engine");
        status.setStatus(result.isSuccess() ? "WARN" : "DOWN");
        status.setState(result.isSuccess() ? "reachable" : "unreachable");
        status.setStatusText(result.isSuccess() ? "reachable" : "unreachable");
        status.setMessage(message);
        status.setProcessMetricsMessage(message);
        status.getDetails().put("commandExitCode", result.getExitCode());
        if (!nullSafe(result.getError()).isEmpty()) {
            status.getDetails().put("stderr", result.getError());
        }
        if (!nullSafe(result.getOutput()).isEmpty()) {
            status.getDetails().put("stdout", result.getOutput());
        }
        return status;
    }

    /**
     * 解析dockerps。
     */
    private List<ComponentStatus> parseDockerPs(String output) {
        List<ComponentStatus> components = new ArrayList<ComponentStatus>();
        if (output == null || output.trim().isEmpty()) {
            return components;
        }

        String[] lines = output.split("\\r?\\n");
        for (String line : lines) {
            if (line == null || line.trim().isEmpty()) {
                continue;
            }
            String[] parts = line.split("\\|\\|", -1);
            if (parts.length < 7) {
                continue;
            }

            ComponentStatus status = new ComponentStatus();
            status.setCode("docker-" + sanitizeCode(parts[1]));
            status.setName(parts[1].trim());
            status.setType("docker-container");
            status.setContainerId(parts[0].trim());
            status.setImage(parts[2].trim());
            status.setState(parts[3].trim());
            status.setStatusText(parts[4].trim());
            status.setRunningFor(parts[5].trim());
            status.setPorts(parts[6].trim());
            status.setEndpoint(parts[6].trim());
            status.setStatus(resolveDockerStatus(status.getState(), status.getStatusText()));
            status.setMessage(resolveDockerMessage(status.getState(), status.getStatusText()));
            status.setProcessName(status.getName());
            status.getDetails().put("image", status.getImage());
            status.getDetails().put("state", status.getState());
            status.getDetails().put("statusText", status.getStatusText());
            if (!status.getPorts().isEmpty()) {
                status.getDetails().put("ports", status.getPorts());
            }
            components.add(status);
        }
        return components;
    }

    /**
     * 解析dockerstats。
     */
    private Map<String, DockerStatsSnapshot> parseDockerStats() {
        DockerCommandResult statsResult = executeCommand(
            "docker", "stats", "--no-stream", "--no-trunc", "--format",
            "{{.ID}}||{{.CPUPerc}}||{{.MemUsage}}||{{.MemPerc}}||{{.NetIO}}||{{.BlockIO}}||{{.PIDs}}"
        );

        Map<String, DockerStatsSnapshot> statsMap = new LinkedHashMap<String, DockerStatsSnapshot>();
        if (!statsResult.isSuccess() || statsResult.getOutput().trim().isEmpty()) {
            return statsMap;
        }

        String[] lines = statsResult.getOutput().split("\\r?\\n");
        for (String line : lines) {
            if (line == null || line.trim().isEmpty()) {
                continue;
            }
            String[] parts = line.split("\\|\\|", -1);
            if (parts.length < 7) {
                continue;
            }
            DockerStatsSnapshot snapshot = new DockerStatsSnapshot();
            snapshot.setContainerId(parts[0].trim());
            snapshot.setCpuUsagePercent(parsePercent(parts[1]));
            snapshot.setMemoryUsageBytes(parseDockerUsageValue(parts[2]));
            snapshot.setMemoryUsagePercent(parsePercent(parts[3]));
            long[] networkIo = parseIoPair(parts[4]);
            snapshot.setNetworkRxBytes(networkIo[0]);
            snapshot.setNetworkTxBytes(networkIo[1]);
            long[] blockIo = parseIoPair(parts[5]);
            snapshot.setBlockReadBytes(blockIo[0]);
            snapshot.setBlockWriteBytes(blockIo[1]);
            snapshot.setPids((int) parseLongValue(parts[6]));
            statsMap.put(snapshot.getContainerId(), snapshot);
        }
        return statsMap;
    }

    /**
     * 应用dockerstats。
     */
    private void applyDockerStats(ComponentStatus component, DockerStatsSnapshot snapshot) {
        component.setLocalProcess(Boolean.TRUE);
        component.setProcessMetricsAvailable(Boolean.TRUE);
        component.setProcessCpuUsagePercent(snapshot.getCpuUsagePercent());
        component.setProcessMemoryBytes(snapshot.getMemoryUsageBytes());
        component.setProcessMemoryUsagePercent(snapshot.getMemoryUsagePercent());
        component.setNetworkRxBytes(snapshot.getNetworkRxBytes());
        component.setNetworkTxBytes(snapshot.getNetworkTxBytes());
        component.setBlockReadBytes(snapshot.getBlockReadBytes());
        component.setBlockWriteBytes(snapshot.getBlockWriteBytes());
        component.setPids(snapshot.getPids());
        component.setProcessMetricsMessage("Container stats collected from Docker");
        component.getDetails().put("networkRx", snapshot.getNetworkRxBytes());
        component.getDetails().put("networkTx", snapshot.getNetworkTxBytes());
        component.getDetails().put("blockRead", snapshot.getBlockReadBytes());
        component.getDetails().put("blockWrite", snapshot.getBlockWriteBytes());
        component.getDetails().put("pids", snapshot.getPids());
    }

    /**
     * 构建摘要。
     */
    private Summary buildSummary(SystemMonitorView view, RuntimeMXBean runtimeMXBean) {
        Summary summary = new Summary();
        summary.setOsName(view.getHost().getOsName());
        summary.setUptimeSeconds(runtimeMXBean.getUptime() / 1000L);
        summary.setCpuUsagePercent(view.getCpu().getSystemUsagePercent());
        summary.setMemoryUsagePercent(view.getMemory().getUsedPercent());

        int totalCount = 0;
        int healthyCount = 0;
        boolean hasDown = false;
        boolean hasWarn = false;

        for (ComponentStatus component : view.getComponents()) {
            totalCount += 1;
            if ("UP".equals(component.getStatus())) {
                healthyCount += 1;
            } else if ("DOWN".equals(component.getStatus())) {
                hasDown = true;
            } else if ("WARN".equals(component.getStatus())) {
                hasWarn = true;
            }
        }

        summary.setHealthyComponentCount(healthyCount);
        summary.setTotalComponentCount(totalCount);
        if (totalCount == 0) {
            summary.setOverallStatus("UNKNOWN");
        } else if (hasDown) {
            summary.setOverallStatus("DOWN");
        } else if (hasWarn || healthyCount < totalCount) {
            summary.setOverallStatus("DEGRADED");
        } else {
            summary.setOverallStatus("HEALTHY");
        }
        return summary;
    }

    /**
     * 解析IP地址列表。
     */
    private List<String> resolveIpAddresses() {
        List<String> addresses = new ArrayList<String>();
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            if (interfaces == null) {
                return addresses;
            }
            while (interfaces.hasMoreElements()) {
                NetworkInterface networkInterface = interfaces.nextElement();
                if (!networkInterface.isUp() || networkInterface.isLoopback() || networkInterface.isVirtual()) {
                    continue;
                }
                Enumeration<InetAddress> inetAddresses = networkInterface.getInetAddresses();
                while (inetAddresses.hasMoreElements()) {
                    InetAddress address = inetAddresses.nextElement();
                    if (address.isLoopbackAddress() || address.isLinkLocalAddress()) {
                        continue;
                    }
                    addresses.add(address.getHostAddress());
                }
            }
        } catch (Exception ex) {
            return Collections.emptyList();
        }
        return addresses;
    }

    /**
     * 解析operatingsystemmxbean。
     */
    private OperatingSystemMXBean resolveOperatingSystemMxBean() {
        java.lang.management.OperatingSystemMXBean operatingSystemMXBean = ManagementFactory.getOperatingSystemMXBean();
        if (operatingSystemMXBean instanceof OperatingSystemMXBean) {
            return (OperatingSystemMXBean) operatingSystemMXBean;
        }
        return null;
    }

    /**
     * 执行command。
     */
    private DockerCommandResult executeCommand(String... command) {
        Process process = null;
        try {
            process = new ProcessBuilder(command).start();
            String stdout = readStream(process.getInputStream());
            String stderr = readStream(process.getErrorStream());
            boolean finished = process.waitFor(COMMAND_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return new DockerCommandResult(-1, stdout, "Command timed out");
            }
            return new DockerCommandResult(process.exitValue(), stdout, stderr);
        } catch (Exception ex) {
            if (process != null) {
                process.destroyForcibly();
            }
            return new DockerCommandResult(-1, "", trimMessage(ex));
        }
    }

    /**
     * 处理stream。
     */
    private String readStream(java.io.InputStream inputStream) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        StringBuilder builder = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            if (builder.length() > 0) {
                builder.append('\n');
            }
            builder.append(line);
        }
        return builder.toString().trim();
    }

    /**
     * 解析docker状态。
     */
    private String resolveDockerStatus(String state, String statusText) {
        String stateValue = nullSafe(state).toLowerCase(Locale.ROOT);
        String statusValue = nullSafe(statusText).toLowerCase(Locale.ROOT);
        if (statusValue.contains("unhealthy") || stateValue.contains("dead") || stateValue.contains("exited")) {
            return "DOWN";
        }
        if (stateValue.contains("restarting") || stateValue.contains("paused") || stateValue.contains("created")) {
            return "WARN";
        }
        if (stateValue.contains("running")) {
            return "UP";
        }
        return "UNKNOWN";
    }

    /**
     * 解析docker消息。
     */
    private String resolveDockerMessage(String state, String statusText) {
        if (!nullSafe(statusText).isEmpty()) {
            return statusText;
        }
        if (!nullSafe(state).isEmpty()) {
            return state;
        }
        return "Docker container status unavailable";
    }

    /**
     * 解析百分比。
     */
    private Double parsePercent(String value) {
        String normalized = nullSafe(value).replace("%", "").trim();
        return roundDouble(parseDouble(normalized));
    }

    /**
     * 解析docker使用率价值。
     */
    private long parseDockerUsageValue(String value) {
        String normalized = nullSafe(value);
        int slashIndex = normalized.indexOf('/');
        if (slashIndex >= 0) {
            normalized = normalized.substring(0, slashIndex);
        }
        return parseHumanBytes(normalized);
    }

    /**
     * 解析iopair。
     */
    private long[] parseIoPair(String value) {
        long[] result = new long[] {0L, 0L};
        String[] parts = nullSafe(value).split("/");
        if (parts.length > 0) {
            result[0] = parseHumanBytes(parts[0]);
        }
        if (parts.length > 1) {
            result[1] = parseHumanBytes(parts[1]);
        }
        return result;
    }

    /**
     * 解析humanbytes。
     */
    private long parseHumanBytes(String value) {
        String normalized = nullSafe(value).trim().replace("iB", "B");
        if (normalized.isEmpty() || "--".equals(normalized)) {
            return 0L;
        }

        int index = 0;
        while (index < normalized.length()) {
            char current = normalized.charAt(index);
            if (!(Character.isDigit(current) || current == '.' || current == '-')) {
                break;
            }
            index += 1;
        }

        double number = parseDouble(normalized.substring(0, index));
        String unit = normalized.substring(index).trim().toUpperCase(Locale.ROOT);
        long multiplier = 1L;
        if ("KB".equals(unit) || "KIB".equals(unit) || "K".equals(unit)) {
            multiplier = 1024L;
        } else if ("MB".equals(unit) || "MIB".equals(unit) || "M".equals(unit)) {
            multiplier = 1024L * 1024L;
        } else if ("GB".equals(unit) || "GIB".equals(unit) || "G".equals(unit)) {
            multiplier = 1024L * 1024L * 1024L;
        } else if ("TB".equals(unit) || "TIB".equals(unit) || "T".equals(unit)) {
            multiplier = 1024L * 1024L * 1024L * 1024L;
        }
        return (long) (number * (double) multiplier);
    }

    /**
     * 规范化百分比。
     */
    private Double normalizePercent(double value) {
        if (Double.isNaN(value) || value < 0D) {
            return 0D;
        }
        return roundDouble(value * 100D);
    }

    /**
     * 处理of。
     */
    private Double percentOf(long used, long total) {
        if (total <= 0L) {
            return 0D;
        }
        return roundDouble((double) used * 100D / (double) total);
    }

    /**
     * 处理double。
     */
    private Double roundDouble(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0D) {
            return 0D;
        }
        return Math.round(value * 100D) / 100D;
    }

    /**
     * 安全获取long。
     */
    private long safeLong(long value) {
        return value < 0L ? 0L : value;
    }

    /**
     * 解析long。
     */
    private Long parseLong(String value) {
        try {
            return Long.valueOf(value.trim());
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * 解析long价值。
     */
    private long parseLongValue(String value) {
        Long parsed = parseLong(value);
        return parsed == null ? 0L : parsed.longValue();
    }

    /**
     * 解析double。
     */
    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (Exception ex) {
            return 0D;
        }
    }

    /**
     * 处理编码。
     */
    private String sanitizeCode(String value) {
        return nullSafe(value).trim().replaceAll("[^a-zA-Z0-9_-]", "-");
    }

    /**
     * 处理消息。
     */
    private String trimMessage(Exception ex) {
        String message = ex.getMessage();
        if (message == null || message.trim().isEmpty()) {
            return ex.getClass().getSimpleName();
        }
        return message.length() > 240 ? message.substring(0, 240) : message;
    }

    /**
     * 处理safe。
     */
    private String nullSafe(String value) {
        return value == null ? "" : value;
    }

    /**
     * dockercommand结果对象。
     */
    private static class DockerCommandResult {

        private final int exitCode;
        private final String output;
        private final String error;

        DockerCommandResult(int exitCode, String output, String error) {
            this.exitCode = exitCode;
            this.output = output == null ? "" : output;
            this.error = error == null ? "" : error;
        }

        /**
         * 获取exit编码。
         */
        public int getExitCode() {
            return exitCode;
        }

        /**
         * 获取output。
         */
        public String getOutput() {
            return output;
        }

        /**
         * 获取error。
         */
        public String getError() {
            return error;
        }

        /**
         * 处理成功标识。
         */
        public boolean isSuccess() {
            return exitCode == 0;
        }
    }

    /**
     * dockerstatssnapshot组件。
     */
    private static class DockerStatsSnapshot {

        private String containerId = "";
        private Double cpuUsagePercent = 0D;
        private Long memoryUsageBytes = 0L;
        private Double memoryUsagePercent = 0D;
        private Long networkRxBytes = 0L;
        private Long networkTxBytes = 0L;
        private Long blockReadBytes = 0L;
        private Long blockWriteBytes = 0L;
        private Integer pids = 0;

        /**
         * 获取ID。
         */
        public String getContainerId() {
            return containerId;
        }

        /**
         * 设置ID。
         */
        public void setContainerId(String containerId) {
            this.containerId = containerId;
        }

        /**
         * 获取CPU使用率。
         */
        public Double getCpuUsagePercent() {
            return cpuUsagePercent;
        }

        /**
         * 设置CPU使用率。
         */
        public void setCpuUsagePercent(Double cpuUsagePercent) {
            this.cpuUsagePercent = cpuUsagePercent;
        }

        /**
         * 获取记忆使用率。
         */
        public Long getMemoryUsageBytes() {
            return memoryUsageBytes;
        }

        /**
         * 设置记忆使用率。
         */
        public void setMemoryUsageBytes(Long memoryUsageBytes) {
            this.memoryUsageBytes = memoryUsageBytes;
        }

        /**
         * 获取内存使用率。
         */
        public Double getMemoryUsagePercent() {
            return memoryUsagePercent;
        }

        /**
         * 设置内存使用率。
         */
        public void setMemoryUsagePercent(Double memoryUsagePercent) {
            this.memoryUsagePercent = memoryUsagePercent;
        }

        /**
         * 获取网络接收字节数。
         */
        public Long getNetworkRxBytes() {
            return networkRxBytes;
        }

        /**
         * 设置网络接收字节数。
         */
        public void setNetworkRxBytes(Long networkRxBytes) {
            this.networkRxBytes = networkRxBytes;
        }

        /**
         * 获取网络发送字节数。
         */
        public Long getNetworkTxBytes() {
            return networkTxBytes;
        }

        /**
         * 设置网络发送字节数。
         */
        public void setNetworkTxBytes(Long networkTxBytes) {
            this.networkTxBytes = networkTxBytes;
        }

        /**
         * 获取块读取字节数。
         */
        public Long getBlockReadBytes() {
            return blockReadBytes;
        }

        /**
         * 设置块读取字节数。
         */
        public void setBlockReadBytes(Long blockReadBytes) {
            this.blockReadBytes = blockReadBytes;
        }

        /**
         * 获取块写入字节数。
         */
        public Long getBlockWriteBytes() {
            return blockWriteBytes;
        }

        /**
         * 设置块写入字节数。
         */
        public void setBlockWriteBytes(Long blockWriteBytes) {
            this.blockWriteBytes = blockWriteBytes;
        }

        /**
         * 获取。
         */
        public Integer getPids() {
            return pids;
        }

        /**
         * 设置。
         */
        public void setPids(Integer pids) {
            this.pids = pids;
        }
    }
}
