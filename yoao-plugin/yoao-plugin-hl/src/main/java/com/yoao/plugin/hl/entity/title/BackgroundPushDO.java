package com.yoao.plugin.hl.entity.title;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 题库试卷和问卷后台推送
 * </p>
 *
 * @author tdd
 * @since 2025-04-07
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_background_push")
@Schema(description = "题库试卷和问卷后台推送")
public class BackgroundPushDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "推送编码")
    @TableField(value = "code")
    private String code;

    @Schema(description = "试卷或问卷编码")
    @TableField(value = "paper_or_vote_code")
    private String paperOrVoteCode;

    @Schema(description = "版本编码")
    @TableField(value = "versions_code")
    private String versionsCode;

    @Schema(description = "推送人编码")
    @TableField(value = "push_customer_code")
    private String pushCustomerCode;

    @Schema(description = "推送人员工工号")
    @TableField(value = "push_employee_code")
    private String pushEmployeeCode;

    @Schema(description = "推送方式")
    @TableField(value = "push_type")
    private String pushType;

    @Schema(description = "上传链接")
    @TableField(value = "upload_link_url")
    private String uploadLinkUrl;

    @Schema(description = "文件名称")
    @TableField(value = "upload_link_name")
    private String uploadLinkName;

    @Schema(description = "是否发送")
    @TableField(value = "is_send")
    private String isSend;

    @Schema(description = "所属模块,试卷、问卷  父：117260403689038888565930")
    @TableField(value = "belong_module")
    private String belongModule;

    @Schema(description = "题库推送内容类型,  父：117653294638868888770800")
    @TableField(value = "push_content_type")
    private String pushContentType;

    @Schema(description = "所属课程信息")
    @TableField(value = "belong_course_info")
    private String belongCourseInfo;
}
