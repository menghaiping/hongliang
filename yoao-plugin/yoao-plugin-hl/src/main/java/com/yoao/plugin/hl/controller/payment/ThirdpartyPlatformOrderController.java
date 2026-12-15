package com.yoao.plugin.hl.controller.payment;


import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.CodeListCanNullRequest;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.service.payment.ThirdpartyPlatformOrderServiceImpl;
import com.yoao.plugin.hl.service.payment.util.AesException;
import com.yoao.plugin.hl.vo.payment.VirtualOrderDeliveryResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author cc
 * @since 2023-03-06
 */
@RestController
@RequestMapping("/api/thirdParty/order")
@Tag(name = "视频号小店订单")
@Slf4j
public class ThirdpartyPlatformOrderController extends BaseController {


    @Autowired
    private ThirdpartyPlatformOrderServiceImpl thirdpartyPlatformOrderService;


    @Operation(summary = "第三方订单支付成功回调")
    @RequestMapping(value = "/orderPaySuccessCallBack")
    @AuthSystem(sign = false, login = false, timestamp = false)
    public String orderPaySuccessCallBack(
            HttpServletRequest request) throws IOException, AesException {
        return thirdpartyPlatformOrderService.orderPaySuccessCallBack(request);
    }

    @Operation(summary = "批量补发微信虚拟支付(米大师xpay)订单发货信息")
    @PostMapping(value = "/pushVirtualPayDeliverInfo")
    @AuthSystem(sign = false, login = false, timestamp = false)
    public ApiResponse<Boolean> pushVirtualPayDeliverInfo(@RequestBody CodeListCanNullRequest req) {
        return ApiResponse.ok(thirdpartyPlatformOrderService.pushVirtualPayDeliverInfo(req));
    }


    @Operation(summary = "查询微信虚拟支付(米大师xpay)订单是否已发货")
    @PostMapping(value = "/queryVirtualPayDeliveryStatus")
    @AuthSystem(sign = false, login = false, timestamp = false)
    public ApiResponse<VirtualOrderDeliveryResult> queryVirtualPayDeliveryStatus(@RequestBody CodeRequest req) {
        return ApiResponse.ok(thirdpartyPlatformOrderService.queryVirtualPayDeliveryStatus("", req.getCode()));
    }

    @Operation(summary = "通知微信虚拟支付(米大师xpay)订单已发货完成")
    @PostMapping(value = "/notifyVirtualPayProvideGoods")
    @AuthSystem(sign = false, login = false, timestamp = false)
    public ApiResponse<Boolean> notifyVirtualPayProvideGoods(@RequestBody CodeRequest req) {
        return ApiResponse.ok(thirdpartyPlatformOrderService.notifyVirtualPayProvideGoods(req.getCode()));
    }
}
