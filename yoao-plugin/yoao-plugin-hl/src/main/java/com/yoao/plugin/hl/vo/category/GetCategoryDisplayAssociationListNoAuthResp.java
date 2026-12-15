package com.yoao.plugin.hl.vo.category;

import com.yoao.boot.entity.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 展示类目关联列表
 * </p>
 *
 * @author myk
 * @since 2020-12-09
 */

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "展示类目关联列表返回-免登")
public class GetCategoryDisplayAssociationListNoAuthResp extends BaseVO {

    @Schema(description = "编码")
    private String code;

    @Schema(description = "课程标题")
    private String title;

    @Schema(description = "单音视频、图文、专栏")
    private String studyType;

    @Schema(description = "主图")
    private String imgMain;


}
