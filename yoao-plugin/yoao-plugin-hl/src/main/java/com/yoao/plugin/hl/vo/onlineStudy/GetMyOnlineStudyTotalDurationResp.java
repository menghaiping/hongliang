package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <p>
 * 移动端-学习总时长
 * </p>
 *
 * @since 2026-10-14
 */
@Getter
@Setter
@ToString
@Tag(name = "移动端-学习总时长")
public class GetMyOnlineStudyTotalDurationResp {

    private static final long serialVersionUID = 1L;

    @Schema(description = "学习总时长（秒）")
    private Long totalDurationTime;

    @Schema(description = "学习总时长文案，如 201时5分")
    private String totalDurationText;

    @Schema(description = "答题次数")
    private Long answerCount;

}
