package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * CategoryDisplayEntityDTO
 * </p>
 *
 * @author myk
 * @since 2020-12-09
 */
@Data
@Schema(description = "GetCategoryDisplayAssociationListNoAuthDTO")
public class GetCategoryDisplayAssociationListNoAuthDTO implements Serializable {

    private static final long serialVersionUID = 1L;


    @Schema(description = "编码")
    private String code;

    @Schema(description = "课程标题")
    private String title;

    @Schema(description = "单音视频、图文、专栏")
    private String studyType;

    @Schema(description = "主图")
    private String imgMain;

}
