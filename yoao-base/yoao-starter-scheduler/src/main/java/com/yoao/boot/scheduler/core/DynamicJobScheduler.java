package com.yoao.boot.scheduler.core;

import java.time.ZoneId;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ScheduledFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.scheduling.support.CronTrigger;

/**
 * 动态定时任务注册器，支持运行时取消并重新注册 cron。
 */
public class DynamicJobScheduler {

    private static final Logger log = LoggerFactory.getLogger(DynamicJobScheduler.class);

    private final ThreadPoolTaskScheduler scheduler;

    private final ZoneId zoneId;

    private final ConcurrentMap<String, ScheduledFuture<?>> futures = new ConcurrentHashMap<String, ScheduledFuture<?>>();

    public DynamicJobScheduler(ThreadPoolTaskScheduler scheduler, String zoneId) {
        this.scheduler = scheduler;
        this.zoneId = ZoneId.of(zoneId == null || zoneId.trim().isEmpty() ? "Asia/Shanghai" : zoneId);
    }

    public void schedule(String taskId, String cronExpression, Runnable task) {
        validateCron(cronExpression);
        cancel(taskId);
        CronTrigger trigger = new CronTrigger(cronExpression, TimeZone.getTimeZone(zoneId));
        ScheduledFuture<?> future = scheduler.schedule(wrap(taskId, task), trigger);
        if (future == null) {
            throw new IllegalStateException("定时任务注册失败：" + taskId);
        }
        futures.put(taskId, future);
    }

    public void reschedule(String taskId, String cronExpression, Runnable task) {
        schedule(taskId, cronExpression, task);
    }

    public void cancel(String taskId) {
        ScheduledFuture<?> future = futures.remove(taskId);
        if (future != null) {
            future.cancel(false);
        }
    }

    public void cancelAll() {
        for (String taskId : scheduledTaskIds()) {
            cancel(taskId);
        }
    }

    public boolean isScheduled(String taskId) {
        ScheduledFuture<?> future = futures.get(taskId);
        return future != null && !future.isCancelled();
    }

    public Set<String> scheduledTaskIds() {
        return new LinkedHashSet<String>(futures.keySet());
    }

    public void validateCron(String cronExpression) {
        CronExpression.parse(cronExpression);
    }

    public ZoneId getZoneId() {
        return zoneId;
    }

    private Runnable wrap(final String taskId, final Runnable task) {
        return new Runnable() {
            @Override
            public void run() {
                try {
                    task.run();
                } catch (Exception ex) {
                    log.error("定时任务执行失败，taskId={}", taskId, ex);
                }
            }
        };
    }
}
