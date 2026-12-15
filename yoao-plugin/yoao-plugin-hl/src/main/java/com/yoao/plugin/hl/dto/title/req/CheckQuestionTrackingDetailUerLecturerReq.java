package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/3/11 15:12
 */

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-03-11 15:12
 **/
@Schema(description = "查看问题详情--讲师 请求参数")
@Data
public class CheckQuestionTrackingDetailUerLecturerReq extends PageRequest {
    private static final long serialVersionUID = -5798754123979625395L;
    @Schema(description = "问题跟踪编码")
    private String lessonCode;
    @Schema(description = "客户名称")
    private String customerName;
}
