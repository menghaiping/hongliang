package com.yoao.boot.datasource;

import java.util.ArrayDeque;
import java.util.Deque;

public final class DataSourceContextHolder {

    private static final ThreadLocal<Deque<String>> CONTEXT = new ThreadLocal<Deque<String>>();

    private DataSourceContextHolder() {
    }

    /**
     * 推送数据。
     */
    public static void push(String dataSourceKey) {
        Deque<String> deque = CONTEXT.get();
        if (deque == null) {
            deque = new ArrayDeque<String>();
            CONTEXT.set(deque);
        }
        deque.push(dataSourceKey);
    }

    /**
     * 处理数据。
     */
    public static String peek() {
        Deque<String> deque = CONTEXT.get();
        return deque == null || deque.isEmpty() ? null : deque.peek();
    }

    /**
     * 处理数据。
     */
    public static void poll() {
        Deque<String> deque = CONTEXT.get();
        if (deque == null || deque.isEmpty()) {
            return;
        }
        deque.pop();
        if (deque.isEmpty()) {
            CONTEXT.remove();
        }
    }

    /**
     * 清理数据。
     */
    public static void clear() {
        CONTEXT.remove();
    }
}

