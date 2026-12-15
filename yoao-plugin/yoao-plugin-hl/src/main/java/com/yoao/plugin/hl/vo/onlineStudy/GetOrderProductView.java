package com.yoao.plugin.hl.vo.onlineStudy;

import com.yoao.plugin.hl.constant.CommonConstant;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 功能描述
 *
 * @author xl
 * @date 2020/12/8 10:40
 */
@Data
@Tag(name = "查询订单产品信息")
@NoArgsConstructor
public class GetOrderProductView implements Serializable {

    private static final long serialVersionUID = -1622870587755153335L;

    @Schema(description = "是否支持多次支付,默认支持")
    private String isMultiplePay = CommonConstant.YES;

    @Schema(description = "产品明细")
    private List<GetOrderProductDetailView> productDetails;

    public static GetOrderProductView initProductList() {
        GetOrderProductView orderProductResp = new GetOrderProductView();
        orderProductResp.setProductDetails(new ArrayList<>());
        return orderProductResp;
    }

}
