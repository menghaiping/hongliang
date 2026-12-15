package com.yoao.boot.scheduler.handler;

/**
 * 业务定时任务处理器。业务插件实现该接口后，可通过 jobKey 绑定数据库中的任务配置。
 */
public interface JobHandler {

    /**
     * 返回唯一任务标识，例如 system.config-refresh。
     */
    String jobKey();

    /**
     * 管理端展示名称。
     */
    default String displayName() {
        return jobKey();
    }

    /**
     * 管理端参数表单定义。没有参数时返回空定义。
     */
    default JobParameterSchema parameterSchema() {
        return JobParameterSchema.empty();
    }

    /**
     * 执行任务逻辑。
     */
    void execute(JobExecutionContext context);
}
