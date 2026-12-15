package com.yoao.plugin.hl.dto.advertisement;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;

/**
 * @ClassName MiniGetAdvertisingInfoReq
 * @Author CYS
 * @Date 2026/7/20 19:08
 * @Description
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "查询广告页抬头入参")
public class MiniGetAdvertisingInfoReq extends BaseRequest {

    @NotBlank
    @Schema(description = "广告位置 父code:17845457549810001669866")
    private String location;
}
