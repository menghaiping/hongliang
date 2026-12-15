package com.yoao.boot.code;

import java.time.Duration;

/**
 * @Auther: admin
 * @Date: 2026/7/24 09:28
 * @Description: CodeSequenceProviders
 */
public class CodeSequenceProviders {

    private static volatile CodeSequenceProvider provider;

    private CodeSequenceProviders() {
    }

    public static void setProvider(CodeSequenceProvider provider) {
        CodeSequenceProviders.provider = provider;
    }

    public static long next(String module, String key, Duration ttl) {
        if (provider == null) {
            throw new IllegalStateException("CodeSequenceProvider 未初始化");
        }
        return provider.next(module, key, ttl);
    }
}
