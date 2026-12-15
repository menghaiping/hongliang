package com.yoao.boot.code;

import java.time.Duration;

public interface CodeSequenceProvider {
    long next(String module, String key, Duration ttl);
}
