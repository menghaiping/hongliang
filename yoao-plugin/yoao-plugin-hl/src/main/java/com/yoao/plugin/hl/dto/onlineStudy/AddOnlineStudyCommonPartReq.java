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
@Schema(description = "线上课程公共部分")
public class AddOnlineStudyCommonPartReq {

    private static final long serialVersionUID = 7381746835073014396L;

    private Long id;

    @Schema(description = "课程图片")
    private List<AddOnlineStudyMaterialReq> onlineStudyMaterials;

    @Schema(description = "所属类别")
    private String categoryCode;
}
