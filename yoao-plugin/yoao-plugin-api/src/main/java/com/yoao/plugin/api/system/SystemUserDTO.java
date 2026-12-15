package com.yoao.plugin.api.system;

import lombok.Data;

/**
 * 跨插件用户信息（编码 + 姓名）
 */
@Data
public class SystemUserDTO {
    /** 用户ID（sys_user 主键） */
    private Long userId;
    /** 用户编码 */
    private String userCode;
    /** 用户姓名 */
    private String userName;
    /** 用户类型 */
    private String userType;
}
