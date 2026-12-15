package com.yoao.plugin.hl.dto.reading;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "配乐保存请求")
public class ReadingSoundtrackSaveRequest extends BaseRequest {

    @IdValue
    @Schema(description = "主键,修改必填", example = "1")
    private Long id;

    @NotBlank
    @Schema(description = "配乐标题")
    private String title;

    @NotBlank
    @Schema(description = "配乐音频地址")
    private String audioPath;

    @Schema(description = "状态",hidden = true)
    private String status;

    @NotNull
    @Schema(description = "音频时长(秒)")
    private Integer audioTime;

    @NotBlank
    @Schema(description = "封面图地址")
    private String coverImgPath;

}
