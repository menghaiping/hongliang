package com.yoao.boot.cache;

/**
 * 缓存预热任务基类。
 * 各插件可以继承该类并注册为 Spring Bean，在应用启动完成后异步执行自己的缓存逻辑。
 */
public abstract class AbstractCacheWarmupTask {

    /**
     * 任务名称，用于日志展示。
     */
    public String name() {
        return getClass().getSimpleName();
    }

    /**
     * 当前预热任务是否启用。
     */
    public boolean enabled() {
        return true;
    }

    /**
     * 执行插件自己的缓存预热逻辑。
     */
    public abstract void warmup();
}