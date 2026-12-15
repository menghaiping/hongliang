package com.yoao.boot.mq;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 通用消息载荷模型。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessagePayload<T> {

    /**
     * 事件类型。
     */
    private String eventType;
    /**
     * 消息体。
     */
    private T body;
    /**
     * 创建时间。
     */
    private LocalDateTime createTime;
    /**
     * 跟踪 ID。
     */
    private String traceId;
}