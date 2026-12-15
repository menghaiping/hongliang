package com.yoao.plugin.system.vo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Data;

/**
 * 系统监控总览视图对象。
 */
@Data
public class SystemMonitorView {

    /**
     * 监控数据生成时间。
     */
    private String generatedAt;
    /**
     * 摘要。
     */
    private Summary summary = new Summary();
    /**
     * 主机。
     */
    private HostInfo host = new HostInfo();
    /**
     * CPU。
     */
    private CpuInfo cpu = new CpuInfo();
    /**
     * 内存信息。
     */
    private MemoryInfo memory = new MemoryInfo();
    /**
     * JVM。
     */
    private JvmInfo jvm = new JvmInfo();
    /**
     * 磁盘列表。
     */
    private List<DiskInfo> disks = new ArrayList<DiskInfo>();
    /**
     * 组件列表。
     */
    private List<ComponentStatus> components = new ArrayList<ComponentStatus>();
    /**
     * 数据库列表。
     */
    private List<DatabaseStatus> databases = new ArrayList<DatabaseStatus>();

    /**
     * 监控摘要信息。
     */
    @Data
    public static class Summary {

        /**
         * 整体状态。
         */
        private String overallStatus = "UNKNOWN";
        /**
         * 健康组件数量。
         */
        private Integer healthyComponentCount = 0;
        /**
         * 组件总数。
         */
        private Integer totalComponentCount = 0;
        /**
         * 操作系统名称。
         */
        private String osName = "";
        /**
         * 运行时长（秒）。
         */
        private Long uptimeSeconds = 0L;
        /**
         * CPU使用率。
         */
        private Double cpuUsagePercent = 0D;
        /**
         * 内存使用率。
         */
        private Double memoryUsagePercent = 0D;
    }

    /**
     * 主机基础信息。
     */
    @Data
    public static class HostInfo {

        /**
         * 主机名。
         */
        private String hostName = "";
        /**
         * 操作系统名称。
         */
        private String osName = "";
        /**
         * 操作系统架构。
         */
        private String osArch = "";
        /**
         * 操作系统版本。
         */
        private String osVersion = "";
        /**
         * Java版本。
         */
        private String javaVersion = "";
        /**
         * 处理器数量。
         */
        private Integer processors = 0;
        /**
         * IP地址列表。
         */
        private List<String> ipAddresses = new ArrayList<String>();
    }

    /**
     * CPU 监控信息。
     */
    @Data
    public static class CpuInfo {

        /**
         * 系统使用率。
         */
        private Double systemUsagePercent = 0D;
        /**
         * 进程使用率。
         */
        private Double processUsagePercent = 0D;
        /**
         * 平均负载。
         */
        private Double loadAverage = 0D;
    }

    /**
     * 内存监控信息。
     */
    @Data
    public static class MemoryInfo {

        /**
         * 物理内存总字节数。
         */
        private Long totalPhysicalBytes = 0L;
        /**
         * 已使用的物理内存字节数。
         */
        private Long usedPhysicalBytes = 0L;
        /**
         * 空闲的物理内存字节数。
         */
        private Long freePhysicalBytes = 0L;
        /**
         * 物理内存使用率。
         */
        private Double usedPercent = 0D;
        /**
         * 交换区总字节数。
         */
        private Long totalSwapBytes = 0L;
        /**
         * 已使用的交换区字节数。
         */
        private Long usedSwapBytes = 0L;
        /**
         * 交换区使用率。
         */
        private Double swapUsedPercent = 0D;
    }

    /**
     * JVM 监控信息。
     */
    @Data
    public static class JvmInfo {

        /**
         * 堆已使用字节数。
         */
        private Long heapUsedBytes = 0L;
        /**
         * 堆最大字节数。
         */
        private Long heapMaxBytes = 0L;
        /**
         * 堆使用率。
         */
        private Double heapUsagePercent = 0D;
        /**
         * 非堆已使用字节数。
         */
        private Long nonHeapUsedBytes = 0L;
        /**
         * 非堆已提交字节数。
         */
        private Long nonHeapCommittedBytes = 0L;
        /**
         * 线程数。
         */
        private Integer threadCount = 0;
        /**
         * 守护线程数。
         */
        private Integer daemonThreadCount = 0;
        /**
         * 启动时间。
         */
        private String startTime = "";
        /**
         * 运行时长（秒）。
         */
        private Long uptimeSeconds = 0L;
    }

    /**
     * 磁盘监控信息。
     */
    @Data
    public static class DiskInfo {

        /**
         * 名称。
         */
        private String name = "";
        /**
         * 路径。
         */
        private String path = "";
        /**
         * 磁盘总字节数。
         */
        private Long totalBytes = 0L;
        /**
         * 已使用字节数。
         */
        private Long usedBytes = 0L;
        /**
         * 空闲字节数。
         */
        private Long freeBytes = 0L;
        /**
         * 使用率百分比。
         */
        private Double usagePercent = 0D;
    }

    /**
     * 组件运行状态信息。
     */
    @Data
    public static class ComponentStatus {

        /**
         * 编码。
         */
        private String code = "";
        /**
         * 名称。
         */
        private String name = "";
        /**
         * 类型。
         */
        private String type = "";
        /**
         * 容器 ID。
         */
        private String containerId = "";
        /**
         * 容器镜像名称。
         */
        private String image = "";
        /**
         * 容器或服务运行状态。
         */
        private String state = "";
        /**
         * 状态文本。
         */
        private String statusText = "";
        /**
         * 运行时长。
         */
        private String runningFor = "";
        /**
         * 暴露端口信息。
         */
        private String ports = "";
        /**
         * 状态。
         */
        private String status = "UNKNOWN";
        /**
         * 消息。
         */
        private String message = "";
        /**
         * 探测耗时，单位毫秒。
         */
        private Long latencyMs = 0L;
        /**
         * 端点。
         */
        private String endpoint = "";
        /**
         * 是否本地进程。
         */
        private Boolean localProcess = Boolean.FALSE;
        /**
         * 是否可获取进程指标。
         */
        private Boolean processMetricsAvailable = Boolean.FALSE;
        /**
         * 进程ID。
         */
        private Long pid = 0L;
        /**
         * 关联的进程数量。
         */
        private Integer pids = 0;
        /**
         * 进程名称。
         */
        private String processName = "";
        /**
         * 进程CPU使用率。
         */
        private Double processCpuUsagePercent = 0D;
        /**
         * 进程内存字节数。
         */
        private Long processMemoryBytes = 0L;
        /**
         * 进程内存使用率。
         */
        private Double processMemoryUsagePercent = 0D;
        /**
         * 网络接收字节数。
         */
        private Long networkRxBytes = 0L;
        /**
         * 网络发送字节数。
         */
        private Long networkTxBytes = 0L;
        /**
         * 块读取字节数。
         */
        private Long blockReadBytes = 0L;
        /**
         * 块写入字节数。
         */
        private Long blockWriteBytes = 0L;
        /**
         * 进程指标说明。
         */
        private String processMetricsMessage = "";
        /**
         * 组件附加明细信息。
         */
        private Map<String, Object> details = new LinkedHashMap<String, Object>();
    }

    /**
     * 数据库运行状态信息。
     */
    @Data
    public static class DatabaseStatus {

        /**
         * 名称。
         */
        private String name = "";
        /**
         * 状态。
         */
        private String status = "UNKNOWN";
        /**
         * 消息。
         */
        private String message = "";
        /**
         * 数据库探测耗时，单位毫秒。
         */
        private Long latencyMs = 0L;
        /**
         * JDBC地址。
         */
        private String jdbcUrl = "";
        /**
         * 驱动名称。
         */
        private String driverName = "";
        /**
         * 数据库产品。
         */
        private String databaseProduct = "";
        /**
         * 数据库版本。
         */
        private String databaseVersion = "";
        /**
         * 是否本地进程。
         */
        private Boolean localProcess = Boolean.FALSE;
        /**
         * 是否可获取进程指标。
         */
        private Boolean processMetricsAvailable = Boolean.FALSE;
        /**
         * 进程ID。
         */
        private Long pid = 0L;
        /**
         * 进程名称。
         */
        private String processName = "";
        /**
         * 进程CPU使用率。
         */
        private Double processCpuUsagePercent = 0D;
        /**
         * 进程内存字节数。
         */
        private Long processMemoryBytes = 0L;
        /**
         * 进程内存使用率。
         */
        private Double processMemoryUsagePercent = 0D;
        /**
         * 进程指标说明。
         */
        private String processMetricsMessage = "";
    }
}
