package com.yoao.boot.cache;

public final class CacheKeyBuilder {

    private CacheKeyBuilder() {
    }

    /**
     * 构建数据。
     */
    public static String build(String prefix, String module, String key) {
        return prefix + ":" + module + ":" + key;
    }
}

