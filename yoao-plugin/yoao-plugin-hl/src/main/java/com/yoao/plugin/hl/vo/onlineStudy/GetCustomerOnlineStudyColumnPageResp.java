package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <p>
 * 移动端-专栏列表
 * </p>
 *
 * @since 2026-10-13
 */
@Getter
@Setter
@ToString
@Tag(name = "移动端-专栏列表")
public class GetCustomerOnlineStudyColumnPageResp {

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

    @Schema(description = "子集数")
    private Integer subNum;

    @Schema(description = "学习人数")
    private Integer learnUserNum;

    @Schema(description = "已学集数")
    private Integer learnedNum;

    @Schema(description = "已学百分比（0-100）")
    private Integer learnedPercent;

    @Schema(description = "是否置顶")
    private String isPreposition;

    @Schema(description = "前置排序")
    private Integer prepositionSort;

    @Schema(description = "是否有权限,父code:yes_no")
    private String isAuthority;

}
