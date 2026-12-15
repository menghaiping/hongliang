package com.yoao.boot.scheduler.config;

import com.yoao.boot.scheduler.core.DynamicJobScheduler;
import com.yoao.boot.scheduler.handler.JobHandler;
import com.yoao.boot.scheduler.handler.JobHandlerRegistry;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

/**
 * 定时任务自动配置，提供动态调度线程池、任务注册器和处理器注册表。
 */
@Configuration
@EnableConfigurationProperties(SchedulerProperties.class)
public class SchedulerConfig {

    /**
     * 动态任务线程池。
     */
    @Bean(destroyMethod = "shutdown")
    @ConditionalOnMissingBean(name = "dynamicTaskScheduler")
    public ThreadPoolTaskScheduler dynamicTaskScheduler(SchedulerProperties properties) {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(Math.max(1, properties.getPoolSize()));
        scheduler.setThreadNamePrefix(properties.getThreadNamePrefix());
        scheduler.setWaitForTasksToCompleteOnShutdown(properties.isWaitForTasksToCompleteOnShutdown());
        scheduler.setAwaitTerminationSeconds(properties.getAwaitTerminationSeconds());
        scheduler.initialize();
        return scheduler;
    }

    /**
     * 动态任务注册器。
     */
    @Bean
    @ConditionalOnMissingBean
    public DynamicJobScheduler dynamicJobScheduler(ThreadPoolTaskScheduler dynamicTaskScheduler,
                                                   SchedulerProperties properties) {
        return new DynamicJobScheduler(dynamicTaskScheduler, properties.getZoneId());
    }

    /**
     * 任务处理器注册表。
     */
    @Bean
    @ConditionalOnMissingBean
    public JobHandlerRegistry jobHandlerRegistry(List<JobHandler> handlers) {
        return new JobHandlerRegistry(handlers);
    }
}
