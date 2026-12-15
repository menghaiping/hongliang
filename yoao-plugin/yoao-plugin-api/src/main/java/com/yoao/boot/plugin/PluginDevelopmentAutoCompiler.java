package com.yoao.boot.plugin;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.plugin.dev-reload", name = "enabled", havingValue = "true")
public class PluginDevelopmentAutoCompiler implements ApplicationListener<ApplicationReadyEvent>, DisposableBean {

    private static final Logger log = LoggerFactory.getLogger(PluginDevelopmentAutoCompiler.class);
    private static final long DEFAULT_POLL_INTERVAL_MS = 1500L;
    private static final long DEFAULT_QUIET_PERIOD_MS = 1200L;

    private final AtomicBoolean started = new AtomicBoolean(false);
    private final AtomicBoolean compiling = new AtomicBoolean(false);

    private volatile ScheduledExecutorService executor;
    private volatile Map<String, DirectorySnapshot> appliedSnapshots = new LinkedHashMap<String, DirectorySnapshot>();
    private volatile Map<String, DirectorySnapshot> pendingSnapshots;
    private volatile long pendingSince;
    private volatile long pollIntervalMs = DEFAULT_POLL_INTERVAL_MS;
    private volatile long quietPeriodMs = DEFAULT_QUIET_PERIOD_MS;
    private volatile File pluginProjectDirectory;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        if (!started.compareAndSet(false, true)) {
            return;
        }

        this.pluginProjectDirectory = resolvePluginProjectDirectory();
        if (this.pluginProjectDirectory == null) {
            log.warn("已启用插件开发态自动编译，但未找到本地 yoao-plugin 工程。");
            return;
        }

        Environment environment = event.getApplicationContext().getEnvironment();
        this.pollIntervalMs = environment.getProperty("app.plugin.dev-reload.poll-interval-ms", Long.class, DEFAULT_POLL_INTERVAL_MS);
        this.quietPeriodMs = environment.getProperty("app.plugin.dev-reload.quiet-period-ms", Long.class, DEFAULT_QUIET_PERIOD_MS);
        this.appliedSnapshots = snapshotDirectories();

        ScheduledExecutorService scheduledExecutor = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "yoao-plugin-dev-compile");
            thread.setDaemon(true);
            return thread;
        });
        this.executor = scheduledExecutor;
        scheduledExecutor.scheduleWithFixedDelay(this::pollDirectories, this.pollIntervalMs, this.pollIntervalMs, TimeUnit.MILLISECONDS);

        log.info("已启用插件开发态自动编译，pollIntervalMs={}，quietPeriodMs={}，插件工程目录={}",
            this.pollIntervalMs,
            this.quietPeriodMs,
            this.pluginProjectDirectory.getAbsolutePath());
    }

    private void pollDirectories() {
        if (this.pluginProjectDirectory == null || this.compiling.get()) {
            return;
        }

        try {
            Map<String, DirectorySnapshot> latestSnapshots = snapshotDirectories();
            if (latestSnapshots.equals(this.appliedSnapshots)) {
                this.pendingSnapshots = null;
                this.pendingSince = 0L;
                return;
            }

            if (!latestSnapshots.equals(this.pendingSnapshots)) {
                this.pendingSnapshots = latestSnapshots;
                this.pendingSince = System.currentTimeMillis();
                return;
            }

            if (System.currentTimeMillis() - this.pendingSince < this.quietPeriodMs) {
                return;
            }

            if (!this.compiling.compareAndSet(false, true)) {
                return;
            }

            try {
                System.setProperty("yoao.plugin.dev-compiling", "true");
                compilePluginProject();
                this.appliedSnapshots = snapshotDirectories();
                log.info("检测到插件源码变化，已完成自动编译。");
            } finally {
                System.clearProperty("yoao.plugin.dev-compiling");
                this.pendingSnapshots = null;
                this.pendingSince = 0L;
                this.compiling.set(false);
            }
        } catch (Exception ex) {
            this.pendingSnapshots = null;
            this.pendingSince = 0L;
            log.warn("插件自动编译失败。", ex);
        }
    }

    private void compilePluginProject() throws IOException, InterruptedException {
        List<String> command = buildCompileCommand();
        log.info("开始执行插件编译命令：{}", String.join(" ", command));

        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.directory(this.pluginProjectDirectory);
        processBuilder.redirectErrorStream(true);

        Process process = processBuilder.start();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                log.info("[plugin-compile] {}", line);
            }
        }

        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new IllegalStateException("插件编译失败，退出码=" + exitCode);
        }
    }

    private List<String> buildCompileCommand() {
        if (isWindows()) {
            return java.util.Arrays.asList("cmd.exe", "/c", "mvn", "-DskipTests", "compile");
        }
        return java.util.Arrays.asList("mvn", "-DskipTests", "compile");
    }

    private Map<String, DirectorySnapshot> snapshotDirectories() {
        Map<String, DirectorySnapshot> snapshots = new LinkedHashMap<String, DirectorySnapshot>();
        for (File moduleDirectory : discoverPluginModuleDirectories()) {
            snapshots.put(moduleDirectory.getAbsolutePath(), DirectorySnapshot.fromModule(moduleDirectory.toPath()));
        }
        return snapshots;
    }

    private List<File> discoverPluginModuleDirectories() {
        if (this.pluginProjectDirectory == null || !this.pluginProjectDirectory.isDirectory()) {
            return Collections.emptyList();
        }

        File[] directories = this.pluginProjectDirectory.listFiles(File::isDirectory);
        if (directories == null) {
            return Collections.emptyList();
        }

        List<File> modules = new ArrayList<File>();
        Collections.addAll(modules, directories);
        modules.sort(Comparator.comparing(File::getName));
        modules.removeIf(module -> !new File(module, "pom.xml").isFile());
        return modules;
    }

    private File resolvePluginProjectDirectory() {
        File userDir = new File(System.getProperty("user.dir", ".")).getAbsoluteFile();
        List<File> candidates = new ArrayList<File>();
        candidates.add(new File(userDir, "yoao-plugin"));
        File parent = userDir.getParentFile();
        if (parent != null) {
            candidates.add(new File(parent, "yoao-plugin"));
        }

        for (File candidate : candidates) {
            if (candidate.isDirectory() && new File(candidate, "pom.xml").isFile()) {
                return candidate;
            }
        }
        return null;
    }

    private boolean isWindows() {
        String osName = System.getProperty("os.name", "");
        return osName.toLowerCase().contains("win");
    }

    @Override
    public void destroy() {
        ScheduledExecutorService scheduledExecutor = this.executor;
        if (scheduledExecutor != null) {
            scheduledExecutor.shutdownNow();
        }
    }

    private static final class DirectorySnapshot {

        private final long fileCount;
        private final long totalSize;
        private final long lastModified;

        private DirectorySnapshot(long fileCount, long totalSize, long lastModified) {
            this.fileCount = fileCount;
            this.totalSize = totalSize;
            this.lastModified = lastModified;
        }

        private static DirectorySnapshot fromModule(Path moduleRoot) {
            SnapshotAccumulator accumulator = new SnapshotAccumulator();
            accumulator.scanFile(moduleRoot.resolve("pom.xml"));
            accumulator.scanDirectory(moduleRoot.resolve("src/main/java"));
            accumulator.scanDirectory(moduleRoot.resolve("src/main/resources"));
            return accumulator.toSnapshot();
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof DirectorySnapshot)) {
                return false;
            }
            DirectorySnapshot that = (DirectorySnapshot) other;
            return this.fileCount == that.fileCount
                && this.totalSize == that.totalSize
                && this.lastModified == that.lastModified;
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.fileCount, this.totalSize, this.lastModified);
        }
    }

    private static final class SnapshotAccumulator {

        private long fileCount;
        private long totalSize;
        private long lastModified;

        private void scanDirectory(Path directory) {
            if (!Files.isDirectory(directory)) {
                return;
            }
            try (java.util.stream.Stream<Path> stream = Files.walk(directory)) {
                stream.forEach(this::scanFile);
            } catch (IOException ex) {
                throw new IllegalStateException("扫描目录失败：" + directory, ex);
            }
        }

        private void scanFile(Path path) {
            if (!Files.isRegularFile(path)) {
                return;
            }
            this.fileCount++;
            try {
                this.totalSize += Files.size(path);
                this.lastModified = Math.max(this.lastModified, Files.getLastModifiedTime(path).toMillis());
            } catch (IOException ex) {
                throw new IllegalStateException("检查文件失败：" + path, ex);
            }
        }

        private DirectorySnapshot toSnapshot() {
            return new DirectorySnapshot(this.fileCount, this.totalSize, this.lastModified);
        }
    }
}