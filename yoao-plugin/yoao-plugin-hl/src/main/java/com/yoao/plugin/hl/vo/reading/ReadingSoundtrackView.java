package com.yoao.plugin.hl.vo.reading;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "朗读配乐表")
public class ReadingSoundtrackView {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "编号", example = "code")
    private String code;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "配乐标题", example = "title")
    private String title;

    @Schema(description = "配乐音频地址", example = "audioPath")
    private String audioPath;

    @Schema(description = "状态", example = "status")
    private String status;

    @Schema(description = "音频时长(秒)")
    private Integer audioTime;

    @Schema(description = "封面图地址", example = "coverImgPath")
    private String coverImgPath;

}
