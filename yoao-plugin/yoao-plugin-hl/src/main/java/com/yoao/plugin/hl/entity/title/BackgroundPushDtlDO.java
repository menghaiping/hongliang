package com.yoao.plugin.hl.entity.title;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 后台推送详情
 * </p>
 *
 * @author tdd
 * @since 2025-04-07
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_background_push_dtl")
@Schema(description = "后台推送详情")
public class BackgroundPushDtlDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "编码")
    @TableField(value = "code")
    private String code;

    @Schema(description = "推送编码")
    @TableField(value = "background_code")
    private String backgroundCode;

    @Schema(description = "推送子类型")
    @TableField(value = "sub_type")
    private String subType;

    @Schema(description = "推送子类型名称")
    @TableField(value = "sub_type_name")
    private String subTypeName;

}
