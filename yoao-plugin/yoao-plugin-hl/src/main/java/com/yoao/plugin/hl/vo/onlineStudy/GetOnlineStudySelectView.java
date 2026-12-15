package com.yoao.plugin.hl.vo.onlineStudy;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 线上课程选择页
 *
 * @author xl
 * @date 2020/9/17 9:44
 */
@Getter
@Setter
@ToString
@Tag(name = "线上课程选择页")
public class GetOnlineStudySelectView extends BaseRequest {
    private static final long serialVersionUID = 5388346179724889191L;

    @Schema(description = "课程编号")
    private String code;

    @Schema(description = "课程名称")
    private String title;

    @Schema(description = "课程价格（/100）")
    private Integer unitPrice;

    @Schema(description = "原价划线价（/100）")
    private Integer initialPrice;

    @Schema(description = "线上课程类型，父：116000632470668888732883")
    private String studyType;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "线上课程类型名称")
    private String studyTypeName;

    @Schema(description = "排序号")
    private Integer sortNo;

    @Schema(description = "主图")
    private String imgMain;

    @Schema(description = "音视频类型,父code:1202101271703258888390276")
    private String mediaType;
}
