package com.yoao.plugin.system.config;

import com.yoao.plugin.system.service.JobDomainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 应用启动后加载已启用的定时任务。
 */
@Component
public class JobScheduleLoader implements CommandLineRunner {

    @Autowired
    private JobDomainService jobDomainService;

    @Override
    public void run(String... args) {
        jobDomainService.loadEnabledJobs();
    }
}
