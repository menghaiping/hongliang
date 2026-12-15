package com.yoao.boot.cache;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * 缓存预热线程池配置。
 */
@Configuration
@EnableConfigurationProperties(CacheWarmupProperties.class)
public class CacheWarmupConfig {

    /**
     * 启动缓存预热使用的线程池。
     */
    @Bean
    public ThreadPoolTaskExecutor cacheWarmupTaskExecutor(CacheWarmupProperties properties) {
        int corePoolSize = Math.max(1, properties.getCorePoolSize());
        int maxPoolSize = Math.max(corePoolSize, properties.getMaxPoolSize());
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(Math.max(0, properties.getQueueCapacity()));
        executor.setKeepAliveSeconds(Math.max(0, properties.getKeepAliveSeconds()));
        executor.setThreadNamePrefix(properties.getThreadNamePrefix());
        executor.setWaitForTasksToCompleteOnShutdown(false);
        executor.initialize();
        return executor;
    }
}