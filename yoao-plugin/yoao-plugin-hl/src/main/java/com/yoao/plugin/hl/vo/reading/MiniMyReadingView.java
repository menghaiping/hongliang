package com.yoao.plugin.hl.vo.reading;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 我的朗读音频-小程序响应参数
 */
@Data
@Schema(description = "我的朗读音频-小程序响应参数")
public class MiniMyReadingView implements Serializable {

    @Schema(description = "朗读音频编码")
    private String code;

    @Schema(description = "朗读标题")
    private String readTitle;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    @Schema(description = "音频时长（秒）")
    private Integer audioTime;

    @Schema(description = "状态：待审核、已通过、未通过")
    private String status;

    @Schema(description = "朗读文件类型")
    private String readFileType;

    @Schema(description = "朗读文件地址")
    private String readFilePath;

}
