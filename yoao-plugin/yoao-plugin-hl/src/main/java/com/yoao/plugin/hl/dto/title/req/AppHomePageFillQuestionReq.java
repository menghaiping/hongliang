package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/9/25 14:02
 */

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-09-25 14:02
 **/
@Schema(description = "app首页填写问题请求参数")
@Data
public class AppHomePageFillQuestionReq extends BaseRequest {
    @Schema(description = "课期编码")
    private String lessonCode;
    @Schema(description = "问题")
    private String questionName;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;
}
