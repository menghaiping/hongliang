package com.yoao.plugin.system.config;

import java.util.concurrent.atomic.AtomicReference;

/**
 * 价值组件。
 */
public class RuntimeValueHolder<T> {

    private final AtomicReference<T> reference;

    public RuntimeValueHolder(T initialValue) {
        this.reference = new AtomicReference<T>(initialValue);
    }

    /**
     * 获取数据。
     */
    public T get() {
        return reference.get();
    }

    /**
     * 设置数据。
     */
    public void set(T value) {
        reference.set(value);
    }
}
