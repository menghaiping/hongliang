package com.yoao.plugin.hl.entity.title;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 富文本图片引用关系。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_rich_text_asset_ref")
public class RichTextAssetRefDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "富文本图片资源ID")
    @TableField(value = "asset_id")
    private Long assetId;

    @Schema(description = "业务类型：TITLE_STEM/TITLE_ANALYSIS/TITLE_OPTION/TITLE_ANSWER/TITLE_EXCHANGE")
    @TableField(value = "biz_type")
    private String bizType;

    @Schema(description = "业务编码")
    @TableField(value = "biz_code")
    private String bizCode;

    @Schema(description = "字段名")
    @TableField(value = "field_name")
    private String fieldName;
}
