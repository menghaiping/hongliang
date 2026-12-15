package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author cc
 * @description:
 * @date 2026/9/16 14:22
 */
@Getter
@Setter
@ToString
@Tag(name = "获取线上课程列表")
@NoArgsConstructor
public class GetOnlineStudyPageReq extends PageRequest {

    private static final long serialVersionUID = -2074483687230608040L;

    @Schema(description = "课程编号(筛选多个则用,拼接)")
    private String code;

    @Schema(description = "课程名称")
    private String title;

    @Schema(description = "课程类型,父：116000632470668888732883")
    private String studyType;

    @Schema(description = "讲师姓名")
    private String lecturerName;

    @Schema(description = "字典状态草稿、上架、下架，父：15973724500420011167510")
    private String status;

    @Schema(description = "字典状态草稿、上架、下架，父：15973724500420011167510")
    private List<String> statusList;

    @Schema(description = "所属类目")
    private String categoryCode;


    @Schema(description = "最小价格")
    private Long minPrice;

    @Schema(description = "最大价格")
    private Long maxPrice;

    @Schema(description = "资源类型")
    private String mediaType;


    @Schema(description = "创建时间--开始", hidden = true)
    private LocalDateTime minGmtCreate;

    @Schema(description = "创建时间--开始")
    private Long minGmtCreateLong;

    @Schema(description = "创建时间--结束", hidden = true)
    private LocalDateTime maxGmtCreate;

    @Schema(description = "创建时间--结束")
    private Long maxGmtCreateLong;

    @Schema(description = "更新时间--开始", hidden = true)
    private LocalDateTime minGmtModified;

    @Schema(description = "更新时间--开始")
    private Long minGmtModifiedLong;

    @Schema(description = "更新时间--结束", hidden = true)
    private LocalDateTime maxGmtModified;

    @Schema(description = "更新时间--结束")
    private Long maxGmtModifiedLong;

    @Schema(description = "归属专栏名称")
    private String belongColumnName;

    @Schema(description = "是否归属专栏")
    private String isBelongColumn;

    @Schema(description = "是否前置")
    private String isPreposition;
}
