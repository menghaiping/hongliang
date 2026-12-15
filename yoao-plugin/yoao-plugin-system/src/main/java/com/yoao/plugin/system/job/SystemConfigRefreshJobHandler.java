package com.yoao.plugin.system.job;

import com.yoao.boot.scheduler.handler.JobExecutionContext;
import com.yoao.boot.scheduler.handler.JobHandler;
import com.yoao.plugin.system.service.ConfigItemDomainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 系统内置任务：刷新支持热更新的运行时配置。
 */
@Component
public class SystemConfigRefreshJobHandler implements JobHandler {

    public static final String JOB_KEY = "system.config-refresh";

    @Autowired
    private ConfigItemDomainService configItemDomainService;

    @Override
    public String jobKey() {
        return JOB_KEY;
    }

    @Override
    public String displayName() {
        return "刷新运行时配置";
    }

    @Override
    public void execute(JobExecutionContext context) {
        configItemDomainService.loadHotRefreshConfigs();
    }
}