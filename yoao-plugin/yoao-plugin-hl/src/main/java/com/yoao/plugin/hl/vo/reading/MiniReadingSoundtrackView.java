package com.yoao.plugin.hl.vo.reading;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @ClassName MiniReadingSoundtrackView
 * @Author CYS
 * @Date 2026/7/21 13:48
 * @Description
 **/

@Data
@Schema(description = "小程序配乐表")
public class MiniReadingSoundtrackView {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "编号", example = "code")
    private String code;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "配乐标题", example = "title")
    private String title;

    @Schema(description = "配乐音频地址", example = "audioPath")
    private String audioPath;

    @Schema(description = "音频时长(秒)")
    private Integer audioTime;

    @Schema(description = "封面图地址", example = "coverImgPath")
    private String coverImgPath;
}
