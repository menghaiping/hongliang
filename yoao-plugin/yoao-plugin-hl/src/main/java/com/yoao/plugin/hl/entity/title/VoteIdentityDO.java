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
 * @since 2024-03-22
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_vote_identity")

public class VoteIdentityDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableField(value = "code")
    private String code;

    @Schema(description = "问卷版本编码")
    @TableField(value = "vote_versions_code")
    private String voteVersionsCode;

    @Schema(description = "问卷编码")
    @TableField(value = "vote_code")
    private String voteCode;

    @Schema(description = "身份编码")
    @TableField(value = "identity_code")
    private String identityCode;

}
