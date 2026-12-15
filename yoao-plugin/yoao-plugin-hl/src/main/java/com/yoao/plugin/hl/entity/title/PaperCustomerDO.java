package com.yoao.plugin.hl.entity.title;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 *
 * </p>
 *
 * @author tdd
 * @since 2023-12-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_paper_customer")

public class PaperCustomerDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableField(value = "code")
    private String code;

    @Schema(description = "试卷编码")
    @TableField(value = "paper_code")
    private String paperCode;

    @Schema(description = "客户编码")
    @TableField(value = "customer_code")
    private String customerCode;

    @Schema(description = "客户id")
    @TableField(value = "customer_user_id")
    private Long customerUserId;

    @Schema(description = "分值")
    @TableField(value = "score")
    private Integer score;

    @Schema(description = "来源")
    @TableField(value = "source")
    private String source;

    @Schema(description = "提交时间")
    @TableField(value = "submit_time")
    private LocalDateTime submitTime;

    @Schema(description = "试卷版本")
    @TableField(value = "paper_versions_code")
    private String paperVersionsCode;

    @Schema(description = "答题入口编码")
    @TableField(value = "entrance_code")
    private String entranceCode;

    @Schema(description = "答题入口来源")
    @TableField(value = "entrance_source")
    private String entranceSource;

    @Schema(description = "答题用时")
    @TableField(value = "use_time")
    private Long useTime;

    @Schema(description = "点评人员")
    @TableField(value = "comment_customer_code")
    private String commentCustomerCode;

    @Schema(description = "点评时间")
    @TableField(value = "comment_time")
    private LocalDateTime commentTime;

    @Schema(description = "分享人编码")
    @TableField(value = "share_customer_code")
    private String shareCustomerCode;

    @Schema(description = "分享人id")
    @TableField(value = "share_customer_user_id")
    private Long shareCustomerUserId;

    @Schema(description = "是否优秀")
    @TableField(value = "is_excellent")
    private String isExcellent;

    @Schema(description = "客户excel答案链接")
    @TableField(value = "excel_url")
    private String excelUrl;

    @Schema(description = "评论人身份名称")
    @TableField(value = "comment_identity_name")
    private String commentIdentityName;

}
