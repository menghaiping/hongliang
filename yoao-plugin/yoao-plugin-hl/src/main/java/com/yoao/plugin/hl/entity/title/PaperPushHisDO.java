package com.yoao.plugin.hl.entity.title;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 课中作业推送记录
 * </p>
 *
 * @author lujc
 * @since 2024-10-21
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_paper_push_his")
@Schema(description = "课中作业推送记录")
public class PaperPushHisDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "编码")
    @TableField(value = "code")
    private String code;

    @Schema(description = "业务编码:课期编号")
    @TableField(value = "relation_code")
    private String relationCode;

    @Schema(description = "作业版本号")
    @TableField(value = "paper_versions_code")
    private String paperVersionsCode;

}
