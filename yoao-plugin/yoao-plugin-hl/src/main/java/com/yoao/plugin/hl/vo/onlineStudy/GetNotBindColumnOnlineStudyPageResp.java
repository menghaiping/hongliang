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
@Tag(name ="获取未绑定专栏音视频列表")
public class GetNotBindColumnOnlineStudyPageResp extends BaseRequest {
    private static final long serialVersionUID = 5388346179724889191L;

    @Schema(name = "课程编号")
    private String code;

    @Schema(name = "课程名称")
    private String title;

    @Schema(name = "讲师名称")
    private String lecturerName;

    @Schema(name = "课程价格（/100）")
    private Integer unitPrice;

    @Schema(name = "原价划线价（/100）")
    private Integer initialPrice;

    @Schema(name = "线上课程类型，父：116000632470668888732883")
    private String studyType;

    @Schema(name = "讲师机构名称")
    private String lecturerOrganizationName;

    @Schema(name = "状态")
    private String status;

    @Schema(description = "音视频类型,父code:1202101271703258888390276")
    private String mediaType;
}
