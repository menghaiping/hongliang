package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/11/27 8:43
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
 * @create: 2025-11-27 08:43
 **/
@Schema(description = "获取登录人未答作业列表请求参数")
@Data
public class GetCustomerNoDoTestPageReq extends PageRequest {
    private static final long serialVersionUID = 23731029967787555L;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;

    @Schema(description = "是否首页，父code：1596682955895228010358")
    private String isHomePage;
}
