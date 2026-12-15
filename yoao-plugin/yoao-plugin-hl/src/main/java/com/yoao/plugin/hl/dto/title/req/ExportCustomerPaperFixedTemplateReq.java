package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/25 13:16
 */

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2025-04-25 13:16
 **/
@Schema(description = "下载客户答案数据（固定模版） 请求参数")
@Data
public class ExportCustomerPaperFixedTemplateReq extends BaseRequest {
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
}
