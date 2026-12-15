package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/12/25 10:38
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
 * @create: 2024-12-25 10:38
 **/
@Schema(description = "推荐学习详情请求参数")
@Data
public class RecommendStudyDtlReq extends BaseRequest {
    private static final long serialVersionUID = -4996358616888100810L;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;
    @Schema(description = "试卷、题目编码")
    private String code;
    @Schema(description = "试卷、题目版本编码")
    private String versionsCode;
    @Schema(description = "位置")
    private String site;
    @Schema(description = "系统终端编码")
    private String terminalCode;
}
