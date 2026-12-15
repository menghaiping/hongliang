package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/6/20 17:49
 */

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data; /**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-06-20 17:49
 **/
@Schema(description = "不会做请求参数")
@Data
public class PushMessageReq extends BaseRequest {
    private static final long serialVersionUID = -993338607779075927L;
    @Schema(description = "作业版本编码")
    private String versionsCode;
    @Schema(description = "题目版本编码")
    private String titleVersionsCode;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;
    @Schema(description = "题目内容")
    private String questionName;
    @Schema(description = "作业名称")
    private String paperName;
//    @Schema(description = "关联内容名称")
//    private String liveOrCourseName;
    @Schema(description = "入口编码")
    private String entranceCode;
}
