package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/7 10:24
 */

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2025-04-07 10:24
 **/
@Schema(description = "获取海报配图请求参数")
@Data
public class GetPosterUrlReq extends BaseRequest {
    private static final long serialVersionUID = 1064854731684217824L;
    @Schema(description = "版本编码")
    private String versionsCode;
}
