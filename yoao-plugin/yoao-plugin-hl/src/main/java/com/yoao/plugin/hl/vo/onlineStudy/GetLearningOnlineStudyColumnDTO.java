package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 移动端-正在学习（专栏）查询结果
 * </p>
 *
 * @since 2026-10-14
 */
@Data
@Tag(name = "GetLearningOnlineStudyColumnDTO", description = "移动端-正在学习（专栏）查询结果")
public class GetLearningOnlineStudyColumnDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "专栏编码")
    private String columnCode;

    @Schema(description = "课程标题")
    private String title;

    @Schema(description = "课程名称")
    private String name;

    @Schema(description = "主图")
    private String imgMain;

    @Schema(description = "学科（类别）编码")
    private String categoryCode;

    @Schema(description = "子集数")
    private Integer subNum;

    @Schema(description = "已学集数")
    private Integer learnedNum;

    @Schema(description = "最近学习时间")
    private LocalDateTime lastLearnTime;

}
