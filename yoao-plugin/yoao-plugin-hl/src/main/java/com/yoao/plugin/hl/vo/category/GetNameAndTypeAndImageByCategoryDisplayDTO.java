package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * <p>
 * GetNameAndTypeAndImageByCategoryDisplayDTO
 * </p>
 *
 * @author myk
 * @since 2020-12-11
 */

@Data
@Schema(description = "GetNameAndTypeAndImageByCategoryDisplayDTO")
public class GetNameAndTypeAndImageByCategoryDisplayDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "id")
    private Long id;

    @Schema(description = "序号")
    private Integer num;

    @Schema(description = "关联内容code")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "客户分类")
    private String customerCourseLevel;

    @Schema(description = "关联内容的类型")
    private String type;

    @Schema(description = "关联内容的状态")
    private String status;

    @Schema(description = "价格")
    private Integer price;

    @Schema(description = "简介")
    private String content;

    @Schema(description = "讲师")
    private List<GetCategoryAssociationListLecturerInfoDTO> lecturer;
}
