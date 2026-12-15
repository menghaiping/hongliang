package com.yoao.plugin.hl.dto.reading;

import com.yoao.boot.common.CodeRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;

/**
 * @ClassName ReadingUpdateIsShowRequest
 * @Author CYS
 * @Date 2026/7/21 10:18
 * @Description
 **/
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "更新朗读音频状态请求")
public class ReadingUpdateIsShowRequest extends CodeRequest {

    @NotBlank
    @Schema(description = "是否展示")
    private String isShow;
}
