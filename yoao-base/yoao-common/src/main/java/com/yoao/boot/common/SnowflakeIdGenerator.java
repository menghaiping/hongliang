package com.yoao.boot.common;

import org.springframework.stereotype.Component;

/**
 * 基于雪花算法的分布式 ID 生成器。
 */
@Component
public class SnowflakeIdGenerator {

    /**
     * 自定义起始时间戳，用于缩短生成 ID 的长度。
     */
    private static final long EPOCH = 1704067200000L;
    /**
     * 机器编号占用的位数。
     */
    private static final long WORKER_ID_BITS = 5L;
    /**
     * 数据中心编号占用的位数。
     */
    private static final long DATACENTER_ID_BITS = 5L;
    /**
     * 同一毫秒内序列号占用的位数。
     */
    private static final long SEQUENCE_BITS = 12L;
    /**
     * 支持的最大机器编号。
     */
    private static final long MAX_WORKER_ID = ~(-1L << WORKER_ID_BITS);
    /**
     * 支持的最大数据中心编号。
     */
    private static final long MAX_DATACENTER_ID = ~(-1L << DATACENTER_ID_BITS);
    /**
     * 机器编号左移位数。
     */
    private static final long WORKER_ID_SHIFT = SEQUENCE_BITS;
    /**
     * 数据中心编号左移位数。
     */
    private static final long DATACENTER_ID_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS;
    /**
     * 时间戳左移位数。
     */
    private static final long TIMESTAMP_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS + DATACENTER_ID_BITS;
    /**
     * 序列号掩码，用于控制同毫秒内的序列范围。
     */
    private static final long SEQUENCE_MASK = ~(-1L << SEQUENCE_BITS);

    /**
     * 当前节点的机器编号。
     */
    private final long workerId = 1L;
    /**
     * 当前节点的数据中心编号。
     */
    private final long datacenterId = 1L;
    /**
     * 同一毫秒内的自增序列。
     */
    private long sequence = 0L;
    /**
     * 上一次生成 ID 时的时间戳。
     */
    private long lastTimestamp = -1L;

    /**
     * 生成下一个全局唯一 ID。
     */
    public synchronized long nextId() {
        if (workerId > MAX_WORKER_ID || datacenterId > MAX_DATACENTER_ID) {
            throw new IllegalStateException("Invalid snowflake worker configuration");
        }
        long timestamp = currentTimeMillis();
        if (timestamp < lastTimestamp) {
            throw new IllegalStateException("Clock moved backwards");
        }
        if (timestamp == lastTimestamp) {
            sequence = (sequence + 1) & SEQUENCE_MASK;
            if (sequence == 0L) {
                timestamp = waitNextMillis(lastTimestamp);
            }
        } else {
            sequence = 0L;
        }
        lastTimestamp = timestamp;
        return ((timestamp - EPOCH) << TIMESTAMP_SHIFT)
            | (datacenterId << DATACENTER_ID_SHIFT)
            | (workerId << WORKER_ID_SHIFT)
            | sequence;
    }

    /**
     * 等待直到进入下一毫秒。
     */
    private long waitNextMillis(long lastTimestampValue) {
        long timestamp = currentTimeMillis();
        while (timestamp <= lastTimestampValue) {
            timestamp = currentTimeMillis();
        }
        return timestamp;
    }

    /**
     * 获取当前时间戳。
     */
    private long currentTimeMillis() {
        return System.currentTimeMillis();
    }
}
