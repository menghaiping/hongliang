package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * @author tdd
 * @data 2026/11/2 15:52
 */
@Data
@Schema(description = "系统用户信息")
public class SysUserInfoView implements Serializable {
    private static final long serialVersionUID = 1L;
    @Schema(description = "用户ID")
    private Long userId;
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "用户编码")
    private String code;
}
