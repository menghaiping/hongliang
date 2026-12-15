package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/11 17:11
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
 * @create: 2024-09-11 17:11
 **/
@Schema(description = "课中作业详情 请求参数")
@Data
public class TestOfflineLessonDtlReq extends BaseRequest {
    private static final long serialVersionUID = 3982602989464598629L;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;
    @Schema(description = "课期编码")
    private String lessonCode;
}
