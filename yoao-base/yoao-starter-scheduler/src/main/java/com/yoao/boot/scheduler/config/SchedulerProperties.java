package com.yoao.boot.scheduler.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 动态定时任务配置项。
 */
@ConfigurationProperties(prefix = "app.scheduler")
public class SchedulerProperties {

    /**
     * 调度线程池大小。
     */
    private int poolSize = 8;

    /**
     * 调度线程名前缀。
     */
    private String threadNamePrefix = "yoao-job-";

    /**
     * 关闭应用时是否等待任务执行完成。
     */
    private boolean waitForTasksToCompleteOnShutdown = true;

    /**
     * 关闭应用时等待任务结束的秒数。
     */
    private int awaitTerminationSeconds = 30;

    /**
     * cron 触发使用的时区。
     */
    private String zoneId = "Asia/Shanghai";

    public int getPoolSize() {
        return poolSize;
    }

    public void setPoolSize(int poolSize) {
        this.poolSize = poolSize;
    }

    public String getThreadNamePrefix() {
        return threadNamePrefix;
    }

    public void setThreadNamePrefix(String threadNamePrefix) {
        this.threadNamePrefix = threadNamePrefix;
    }

    public boolean isWaitForTasksToCompleteOnShutdown() {
        return waitForTasksToCompleteOnShutdown;
    }

    public void setWaitForTasksToCompleteOnShutdown(boolean waitForTasksToCompleteOnShutdown) {
        this.waitForTasksToCompleteOnShutdown = waitForTasksToCompleteOnShutdown;
    }

    public int getAwaitTerminationSeconds() {
        return awaitTerminationSeconds;
    }

    public void setAwaitTerminationSeconds(int awaitTerminationSeconds) {
        this.awaitTerminationSeconds = awaitTerminationSeconds;
    }

    public String getZoneId() {
        return zoneId;
    }

    public void setZoneId(String zoneId) {
        this.zoneId = zoneId;
    }
}
