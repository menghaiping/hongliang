package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author cc
 * @description:
 * @date 2026/9/16 14:23
 */
@Getter
@Setter
@ToString
@Tag(name = "获取线上课程选择页")
public class GetOnlineStudySelectReq extends PageRequest {
    private static final long serialVersionUID = 7504444130934175033L;

    @Schema(description = "查询的线上课程类型，父：116000632470668888732883")
    private List<String> studyType;

    @Schema(description = "过滤线上课程编号")
    List<String> onlineStudyCodes;

    @Schema(description = "课程编号-筛选条件")
    private String onlineStudyCode;

    @Schema(description = "课程名称-筛选条件")
    private String title;

    @Schema(description = "线上课程编号查询条件")
    private List<String> onlineStudyCodesFind;

    @Schema(description = "课程状态")
    private List<String> status;

}
