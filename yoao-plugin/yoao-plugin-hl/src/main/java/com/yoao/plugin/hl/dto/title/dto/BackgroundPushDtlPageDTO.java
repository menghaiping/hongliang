package com.yoao.plugin.hl.dto.title.dto;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/8 8:54
 */

  
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-04-08 08:54
 **/
@Schema(description = "后台推送详情列表 返回参数")
@Data
public class BackgroundPushDtlPageDTO implements Serializable {
    private static final long serialVersionUID = 1215808522281928677L;
    @Schema(description = "推送人 客户code")
    private String customerCode;
    @Schema(description = "员工工号")
    private String employeeCode;
    @Schema(description = "推送时间")
    private LocalDateTime pushTime;
    @Schema(description = "推送方式")
    private String pushType;
    @Schema(description = "子类型")
    private List<SubPushTypeInfoDTO> subPushTypeInfoList;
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
    @Schema(description = "所属课程信息")
    private String belongCourseInfo;
}
