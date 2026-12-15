package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/11/5 10:27
 */

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-11-05 10:27
 **/
@Schema(description = "校验客户是否拥有问题跟踪请求参数")
@Data
public class IsHaveQuestionTracking extends BaseRequest {
    private static final long serialVersionUID = 6945017260246845707L;
    @Schema(description = "课期编码")
    private String lessonCode;
    @Schema(description = "客户编码")
    private String customerCode;
}
