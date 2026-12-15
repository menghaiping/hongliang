package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/23 15:01
 */

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-09-23 15:01
 **/
@Schema(description = "添加关联信息 请求参数")
@Data
public class AddTitleBlankRelevanceInfoReq extends BaseRequest {
    private static final long serialVersionUID = 4489203762879940627L;
    @Schema(description = "关联编码")
    private String relevanceCode;
    @Schema(description = "关联产品编码")
    private String relevanceProductCode;
    @Schema(description = "关联产品类型")
    private String productType;
    @Schema(description = "归属模块")
    private String belongModule;

}
