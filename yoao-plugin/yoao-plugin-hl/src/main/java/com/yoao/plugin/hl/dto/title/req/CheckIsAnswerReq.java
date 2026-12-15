package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/10/11 16:27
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
 * @create: 2024-10-11 16:27
 **/
@Schema(description = "校验是否已答请求参数")
@Data
public class CheckIsAnswerReq extends BaseRequest {
    private static final long serialVersionUID = 7942470604196855960L;
    @Schema(description = "问卷、试卷版本编码")
    private String versionsCode;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;
    @Schema(description = "答题入口编码")
    private String entranceCode;
    @Schema(description = "答题入口来源 父：117241388026158888999898")
    private String entranceSource;
}
