package com.yoao.boot.cache;

import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

/**
 * 应用启动完成后的缓存预热入口。
 */
@Component
public class CacheWarmupInitializer implements ApplicationListener<ApplicationReadyEvent> {

    private static final Logger log = LoggerFactory.getLogger(CacheWarmupInitializer.class);

    private final ObjectProvider<AbstractCacheWarmupTask> taskProvider;
    private final ThreadPoolTaskExecutor cacheWarmupTaskExecutor;
    private final CacheWarmupProperties properties;

    public CacheWarmupInitializer(ObjectProvider<AbstractCacheWarmupTask> taskProvider,
                                  @Qualifier("cacheWarmupTaskExecutor") ThreadPoolTaskExecutor cacheWarmupTaskExecutor,
                                  CacheWarmupProperties properties) {
        this.taskProvider = taskProvider;
        this.cacheWarmupTaskExecutor = cacheWarmupTaskExecutor;
        this.properties = properties;
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        if (!properties.isEnabled()) {
            log.info("Cache warmup is disabled.");
            return;
        }
        List<AbstractCacheWarmupTask> tasks = taskProvider.orderedStream()
            .filter(AbstractCacheWarmupTask::enabled)
            .collect(Collectors.toList());
        if (tasks.isEmpty()) {
            log.info("No cache warmup task found.");
            return;
        }
        log.info("Submitting {} cache warmup task(s).", tasks.size());
        for (AbstractCacheWarmupTask task : tasks) {
            submitTask(task);
        }
    }

    private void submitTask(AbstractCacheWarmupTask task) {
        try {
            cacheWarmupTaskExecutor.execute(new Runnable() {
                @Override
                public void run() {
                    runTask(task);
                }
            });
        } catch (RuntimeException ex) {
            log.warn("Cache warmup task [{}] rejected.", task.name(), ex);
        }
    }

    private void runTask(AbstractCacheWarmupTask task) {
        String taskName = task.name();
        long start = System.currentTimeMillis();
        try {
            log.info("Cache warmup task [{}] started.", taskName);
            task.warmup();
            log.info("Cache warmup task [{}] finished in {} ms.", taskName, System.currentTimeMillis() - start);
        } catch (Exception ex) {
            log.warn("Cache warmup task [{}] failed.", taskName, ex);
        }
    }
}