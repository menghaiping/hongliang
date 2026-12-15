package com.yoao.plugin.hl.controller.payment;


import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.MobileAuthMode;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.pay.response.PayResp;
import com.yoao.boot.utils.RequestUtil;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.payment.AddOrderTradeDtlAndPayReq;
import com.yoao.plugin.hl.service.payment.OrderTradeDtlServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 订单支付明细表 前端控制器
 * </p>
 *
 * @author xl
 * @since 2020-11-24
 */
@RestController
@RequestMapping("/api/orderTradeDtl")
@Tag(name = "ORDER - 订单支付明细")
public class OrderTradeDtlController extends BaseController {

    @Autowired
    private OrderTradeDtlServiceImpl orderTradeDtlServiceImpl;


    @Operation(summary = "订单支付-新增订单支付明细并且发起支付-C端")
    @PostMapping(value = "/addOrderTradeDtlAndPay")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    public ApiResponse<PayResp> addOrderTradeDtlAndPay(@RequestBody AddOrderTradeDtlAndPayReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        req.setClientIp(RequestUtil.getClientIP(RequestUtil.getRequest()));
        req.setUserId(this.getCurrentCustomerId());
        req.setUserCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(orderTradeDtlServiceImpl.addOrderTradeDtlAndPay(req));
    }


}
