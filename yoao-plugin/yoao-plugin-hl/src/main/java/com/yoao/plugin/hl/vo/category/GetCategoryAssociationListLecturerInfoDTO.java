package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 基础类目关联DTO
 * </p>
 *
 * @author myk
 * @since 2020-11-30
 */
@Data
@Schema(description = "GetCategoryAssociationListLecturerInfoDTO")
public class GetCategoryAssociationListLecturerInfoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "讲师code")
    private String code;

    @Schema(description = "讲师名称")
    private String name;
}
