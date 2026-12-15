package com.yoao.plugin.hl.dto.reading;

import com.yoao.boot.common.CodeListRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;

/**
 * @ClassName ReadingReviewRequest
 * @Author CYS
 * @Date 2026/8/31 17:00
 * @Description 朗读音频审核请求
 **/
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "朗读音频审核请求")
public class ReadingReviewRequest extends CodeListRequest {

    @NotBlank
    @Schema(description = "审核状态 ，父code：17881542960310001469758")
    private String reviewStatus;

    @Length(max = 500, message = "审核说明长度不能超过500个字符")
    @Schema(description = "审核说明")
    private String reviewReason;
}
