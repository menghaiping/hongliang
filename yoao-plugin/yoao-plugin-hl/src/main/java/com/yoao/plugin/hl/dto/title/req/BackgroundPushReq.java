package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/7 16:12
 */

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2025-04-07 16:12
 **/
@Schema(description = "后台推送 请求参数")
@Data
public class BackgroundPushReq extends BaseRequest {
    private static final long serialVersionUID = 8498414171923625679L;
    @Schema(description = "试卷、问卷编码")
    private String code;
    @Schema(description = "试卷、问卷版本编码")
    private String versionsCode;
    @Schema(description = "推送方式", required = true)
    private String pushType;
    @Schema(description = "推送信息")
    private List<PushInfo> pushInfoList;
    @Schema(description = "推送人编码", hidden = true)
    private String customerCode;
    @Schema(description = "推送人员工工号", hidden = true)
    private String pushEmployeeCode;
    @Schema(description = "上传链接")
    private String uploadLinkUrl;
    @Schema(description = "文件名称")
    private String uploadLinkName;
    @Schema(description = "所属模块,试卷、问卷  父：117260403689038888565930", required = true)
    private String belongModule;
    @Schema(description = "题库推送内容类型,  父：117653294638868888770800", required = true)
    private String pushContentType;
    @Schema(description = "所属课程信息")
    @Size(max = 100, message = "所属课程信息最多输入100字")
    private String belongCourseInfo;

}
