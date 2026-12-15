package com.yoao.boot.mongo;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 审计持久化模型。
 */
@Data
public class OperationAuditRecord {

    /**
     * 用户ID。
     */
    private Long userId;
    /**
     * 用户名。
     */
    private String username;
    /**
     * 模块。
     */
    private String module;
    /**
     * 操作。
     */
    private String action;
    /**
     * 业务主键。
     */
    private String businessKey;
    /**
     * 详情。
     */
    private String detail;
    /**
     * 创建at。
     */
    private LocalDateTime createTime;
}
