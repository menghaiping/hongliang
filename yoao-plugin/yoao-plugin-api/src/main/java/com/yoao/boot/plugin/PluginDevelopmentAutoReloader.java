package com.yoao.boot.plugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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
public class PluginDevelopmentAutoReloader implements ApplicationListener<ApplicationReadyEvent>, DisposableBean {

    private static final Logger log = LoggerFactory.getLogger(PluginDevelopmentAutoReloader.class);
    private static final long DEFAULT_POLL_INTERVAL_MS = 1500L;
    private static final long DEFAULT_QUIET_PERIOD_MS = 1200L;

    private final PluginManager pluginManager;
    private final AtomicBoolean started = new AtomicBoolean(false);

    private volatile ScheduledExecutorService executor;
    private volatile Map<String, DirectorySnapshot> appliedSnapshots = new LinkedHashMap<String, DirectorySnapshot>();
    private volatile Map<String, DirectorySnapshot> pendingSnapshots;
    private volatile long pendingSince;
    private volatile long pollIntervalMs = DEFAULT_POLL_INTERVAL_MS;
    private volatile long quietPeriodMs = DEFAULT_QUIET_PERIOD_MS;

    public PluginDevelopmentAutoReloader(PluginManager pluginManager) {
        this.pluginManager = pluginManager;
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        if (!started.compareAndSet(false, true)) {
            return;
        }
        Environment environment = event.getApplicationContext().getEnvironment();
        this.pollIntervalMs = environment.getProperty("app.plugin.dev-reload.poll-interval-ms", Long.class, DEFAULT_POLL_INTERVAL_MS);
        this.quietPeriodMs = environment.getProperty("app.plugin.dev-reload.quiet-period-ms", Long.class, DEFAULT_QUIET_PERIOD_MS);
        this.appliedSnapshots = snapshotDirectories();

        ScheduledExecutorService scheduledExecutor = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "yoao-plugin-dev-reload");
            thread.setDaemon(true);
            return thread;
        });
        this.executor = scheduledExecutor;
        scheduledExecutor.scheduleWithFixedDelay(this::pollDirectories, this.pollIntervalMs, this.pollIntervalMs, TimeUnit.MILLISECONDS);

        log.info("已启用插件开发态自动重载，pollIntervalMs={}，quietPeriodMs={}，监听目录={}",
            this.pollIntervalMs,
            this.quietPeriodMs,
            this.appliedSnapshots.keySet());
    }

    private void pollDirectories() {
        if (Boolean.getBoolean("yoao.plugin.dev-compiling")) {
            return;
        }
        try {
            Map<String, DirectorySnapshot> latestSnapshots = snapshotDirectories();
            if (latestSnapshots.equals(appliedSnapshots)) {
                pendingSnapshots = null;
                pendingSince = 0L;
                return;
            }

            if (!latestSnapshots.equals(pendingSnapshots)) {
                pendingSnapshots = latestSnapshots;
                pendingSince = System.currentTimeMillis();
                return;
            }

            if (System.currentTimeMillis() - pendingSince < quietPeriodMs) {
                return;
            }

            pluginManager.reload();
            appliedSnapshots = latestSnapshots;
            pendingSnapshots = null;
            pendingSince = 0L;
            log.info("检测到插件编译产物变化，已自动重载插件：{}", latestSnapshots.keySet());
        } catch (Exception ex) {
            appliedSnapshots = pendingSnapshots != null ? pendingSnapshots : appliedSnapshots;
            pendingSnapshots = null;
            pendingSince = 0L;
            log.warn("检测到插件变化后自动重载失败", ex);
        }
    }

    private Map<String, DirectorySnapshot> snapshotDirectories() {
        Map<String, DirectorySnapshot> snapshots = new LinkedHashMap<String, DirectorySnapshot>();
        List<File> directories = PluginBootstrap.discoverLocalPluginClassDirectories();
        for (File directory : directories) {
            snapshots.put(directory.getAbsolutePath(), DirectorySnapshot.from(directory.toPath()));
        }
        return snapshots;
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

        private static DirectorySnapshot from(Path root) {
            long files = 0L;
            long size = 0L;
            long modified = 0L;
            try (java.util.stream.Stream<Path> stream = Files.walk(root)) {
                java.util.Iterator<Path> iterator = stream.iterator();
                while (iterator.hasNext()) {
                    Path path = iterator.next();
                    if (!Files.isRegularFile(path)) {
                        continue;
                    }
                    files++;
                    try {
                        size += Files.size(path);
                        modified = Math.max(modified, Files.getLastModifiedTime(path).toMillis());
                    } catch (IOException ex) {
                        throw new IllegalStateException("检查插件编译产物失败：" + path, ex);
                    }
                }
            } catch (IOException ex) {
                throw new IllegalStateException("扫描插件编译目录失败：" + root, ex);
            }
            return new DirectorySnapshot(files, size, modified);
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
            return fileCount == that.fileCount && totalSize == that.totalSize && lastModified == that.lastModified;
        }

        @Override
        public int hashCode() {
            return Objects.hash(fileCount, totalSize, lastModified);
        }
    }
}