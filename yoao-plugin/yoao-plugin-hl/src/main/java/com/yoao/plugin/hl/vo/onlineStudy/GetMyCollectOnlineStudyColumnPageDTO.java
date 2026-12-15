package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 移动端-我的收藏（专栏）查询结果
 * </p>
 *
 * @since 2026-10-14
 */
@Data
@Tag(name = "GetMyCollectOnlineStudyColumnPageDTO", description = "移动端-我的收藏（专栏）查询结果")
public class GetMyCollectOnlineStudyColumnPageDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "专栏编码")
    private String columnCode;

    @Schema(description = "课程标题")
    private String title;

    @Schema(description = "课程名称")
    private String name;

    @Schema(description = "主图")
    private String imgMain;

    @Schema(description = "课程价格（分）")
    private Integer unitPrice;

    @Schema(description = "原价划线价（分）")
    private Integer initialPrice;

    @Schema(description = "学科（类别）编码")
    private String categoryCode;

    @Schema(description = "收藏时间")
    private LocalDateTime collectTime;

}
