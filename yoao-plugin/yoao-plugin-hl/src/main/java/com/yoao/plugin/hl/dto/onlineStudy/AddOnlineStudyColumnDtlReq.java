package com.yoao.plugin.hl.dto.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author cc
 * @description:
 * @date 2026/9/16 14:02
 */
@Getter
@Setter
@ToString
@Schema(description = "线上课程详情--专栏关联信息")
public class AddOnlineStudyColumnDtlReq implements Serializable {
    private static final long serialVersionUID = 2399998490583216861L;

    @Schema(description = "线上课程编号")
    private String onlineStudyCode;

    @Schema(description = "排序号")
    private Integer sortNo;
}
