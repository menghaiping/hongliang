package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * <p>
 * 移动端-我的收藏（专栏）
 * </p>
 *
 * @since 2026-10-14
 */
@Getter
@Setter
@ToString
@Tag(name = "移动端-我的收藏（专栏）")
public class GetMyCollectOnlineStudyColumnPageResp {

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

    @Schema(description = "学科（类别）名称")
    private String categoryName;

    @Schema(description = "收藏时间")
    @DateTimeFormat
    private LocalDateTime collectTime;

}
