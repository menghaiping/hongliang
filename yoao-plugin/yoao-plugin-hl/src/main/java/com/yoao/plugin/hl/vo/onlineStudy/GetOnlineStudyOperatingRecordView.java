package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 线上课程操作记录返回（兼容 zhenghe-bmp 的 OnlineStudyOperatingRecordResp）
 *
 * @author tdd
 */
@Getter
@Setter
@ToString
@Tag(name = "线上课程操作记录返回")
public class GetOnlineStudyOperatingRecordView {

    private static final long serialVersionUID = 1L;

    @Schema(description = "记录id")
    private Long id;

    @Schema(description = "操作时间")
    @DateTimeFormat
    private LocalDateTime gmtCreate;

    @Schema(description = "操作内容")
    private String operatingContent;

    @Schema(description = "操作人 名称(编码)")
    private String operator;

    @Schema(description = "操作前状态字典值")
    private String operatingFrontStatus;

    @Schema(description = "操作前状态")
    private String operatingFrontStatusName;

    @Schema(description = "操作后状态字典值")
    private String operatingLaterStatus;

    @Schema(description = "操作后状态")
    private String operatingLaterStatusName;
}
