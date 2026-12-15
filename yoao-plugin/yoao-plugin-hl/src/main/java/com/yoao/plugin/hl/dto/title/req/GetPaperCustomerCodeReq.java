package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/11/11 9:23
 */

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-11-11 09:23
 **/
@Schema(description = "获取客户回答试卷编码请求参数")
@Data
public class GetPaperCustomerCodeReq extends BaseRequest {
    private static final long serialVersionUID = 2600185652062160868L;

    @Schema(description = "课期编码", required = true)
    private String offlineLessonCode;

    @Schema(description = "客户编码", required = true)
    private String customerCode;

    @Schema(description = "版本编码")
    private String versionsCode;

}
