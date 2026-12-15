package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/7 17:58
 */

import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-04-07 17:58
 **/
@Schema(description = "后台推送详情列表 返回参数")
@Data
public class BackgroundPushDtlPageResp implements Serializable {
    private static final long serialVersionUID = -2476761802943045176L;
    @Schema(description = "推送人 客户code+员工编码")
    private String pushCustomer;
    @Schema(description = "推送时间")
    @DateTimeFormat
    private LocalDateTime pushTime;
    @Schema(description = "推送方式--字典值")
    private String pushType;
    @Schema(description = "推送方式")
    private String pushTypeName;
    @Schema(description = "子类型")
    private String subPushTypeName;
    @Schema(description = "是否已推送")
    private String isPush;
    @Schema(description = "上传链接")
    private String uploadLinkUrl;
    @Schema(description = "文件名称")
    private String uploadLinkName;
    @Schema(description = "是否发送")
    private String isSend;
    @Schema(description = "题库推送内容类型,  父：117653294638868888770800")
    private String pushContentType;
    private String pushContentTypeName;
    @Schema(description = "所属课程信息")
    private String belongCourseInfo;

}
