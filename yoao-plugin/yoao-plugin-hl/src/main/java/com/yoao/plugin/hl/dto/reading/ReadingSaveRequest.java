package com.yoao.plugin.hl.dto.reading;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "能量朗读音频表保存请求")
public class ReadingSaveRequest extends BaseRequest {

    @NotBlank
    @Schema(description = "朗读文件类型，父code：17846007431740001359395")
    private String readFileType;

    @NotBlank
    @Schema(description = "朗读文件地址")
    private String readFilePath;

    @NotNull
    @Schema(description = "音频文件时长(秒)")
    private Integer audioTime;

    @NotBlank
    @Schema(description = "朗读标题")
    private String readTitle;

    @NotBlank
    @Schema(description = "朗读稿件编码")
    private String manuscriptCode;

    @Schema(description = "是否显示", hidden = true)
    private String isShow;

    @Schema(description = "总查看量", hidden = true)
    private Long totalViewNum;

    @Schema(description = "发布客户用户id", hidden = true)
    private Long customerUserId;

    @Schema(description = "发布客户用户code", hidden = true)
    private String customerUserCode;

    @Schema(description = "朗读文件封面图")
    private String readFileCoverImg;


}
