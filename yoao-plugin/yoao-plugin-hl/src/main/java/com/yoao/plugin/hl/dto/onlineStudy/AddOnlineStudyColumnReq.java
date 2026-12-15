package com.yoao.plugin.hl.dto.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author cc
 * @description: 新建线上课程--专栏
 * @date 2026/9/16 14:02
 */
@Getter
@Setter
@ToString
@Schema(description = "线上课程详情--专栏")
public class AddOnlineStudyColumnReq extends AddOnlineStudyReq {

    private static final long serialVersionUID = 573806437894876256L;

    @Schema(description = "介绍视频")
    private String introMedia;

    @Schema(description = "介绍视频时长(秒)")
    private Long introMediaTime;

    @Schema(description = "关联线上课程")
    private List<AddOnlineStudyColumnDtlReq> onlineStudyColumnDtls;

}
