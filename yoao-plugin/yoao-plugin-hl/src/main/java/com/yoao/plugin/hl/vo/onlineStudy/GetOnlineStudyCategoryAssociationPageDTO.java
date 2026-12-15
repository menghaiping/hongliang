package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;

/**
 * 功能描述
 *
 * @author xl
 * @date 2021/1/6 13:43
 */
@Data
@Tag(name="线上课程类目DTO")
public class GetOnlineStudyCategoryAssociationPageDTO implements Serializable {

    private static final long serialVersionUID = 7089108708995401956L;
    @Schema(description ="id")
    private Long id;

    @Schema(description ="名称")
    private String name;

    @Schema(description ="code")
    private String code;

    @Schema(description ="图片")
    private String image;

    @Schema(description ="类型 code 例如：单课 组合课    图文 等等.....")
    private String type;

    @Schema(description ="类型 例如：单课 组合课    图文 等等.....")
    private String typeName;

    @Schema(description ="状态code")
    private String status;

    @Schema(description ="状态Name")
    private String statusName;

    @Schema(description ="前端排序")
    private Integer sortNo;
}
