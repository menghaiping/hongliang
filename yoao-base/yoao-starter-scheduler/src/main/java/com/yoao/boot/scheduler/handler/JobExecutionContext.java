package com.yoao.boot.scheduler.handler;

import java.time.LocalDateTime;

/**
 * 定时任务执行上下文。
 */
public class JobExecutionContext {

    /**
     * 任务配置ID。
     */
    private final Long jobId;

    /**
     * 任务处理器标识。
     */
    private final String jobKey;

    /**
     * 任务参数，建议使用 JSON 字符串。
     */
    private final String params;

    /**
     * 本次触发时间。
     */
    private final LocalDateTime triggerTime;

    public JobExecutionContext(Long jobId, String jobKey, String params, LocalDateTime triggerTime) {
        this.jobId = jobId;
        this.jobKey = jobKey;
        this.params = params;
        this.triggerTime = triggerTime;
    }

    public Long getJobId() {
        return jobId;
    }

    public String getJobKey() {
        return jobKey;
    }

    public String getParams() {
        return params;
    }

    public LocalDateTime getTriggerTime() {
        return triggerTime;
    }
}
