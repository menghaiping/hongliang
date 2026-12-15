package com.yoao.plugin.hl.entity.title;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 *
 * </p>
 *
 * @author tdd
 * @since 2025-08-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_title_exchange")

public class TitleExchangeDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableField(value = "code")
    private String code;

    @Schema(description = "题目编码")
    @TableField(value = "title_code")
    private String titleCode;

    @Schema(description = "题目版本号")
    @TableField(value = "title_versions_code")
    private String titleVersionsCode;

    @Schema(description = "交换体")
    @TableField(value = "exchange_content")
    private String exchangeContent;

}
