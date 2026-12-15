package com.yoao.plugin.api.system.customerUser;

import lombok.Data;

/**
 * 客户用户信息
 */
@Data
public class CustomerUserInfoDTO {
    /** 用户ID */
    private Long id;
    /** 用户编码 */
    private String code;
    /** 用户姓名 */
    private String name;
    /** 头像 */
    private String headImg;
    /** 手机号 */
    private String phone;
}
