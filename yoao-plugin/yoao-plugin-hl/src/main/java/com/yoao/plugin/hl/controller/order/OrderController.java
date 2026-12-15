package com.yoao.plugin.hl.controller.order;


import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.MobileAuthMode;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.onlineStudy.GetOnlineOrderPageReq;
import com.yoao.plugin.hl.dto.order.AddStudyOrderReq;
import com.yoao.plugin.hl.dto.order.CancelOrderReq;
import com.yoao.plugin.hl.dto.order.CloseOrderReq;
import com.yoao.plugin.hl.service.order.StudyOrderServiceImpl;
import com.yoao.plugin.hl.service.payment.OrderTradeDtlServiceImpl;
import com.yoao.plugin.hl.vo.order.AddStudyOrderResp;
import com.yoao.plugin.hl.vo.order.GetOnlineOrderTotalResp;
import com.yoao.plugin.hl.vo.payment.GetPaymentModeListResp;
import com.yoao.plugin.hl.vo.payment.GetPaymentResultView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 订单表 前端控制器(下单)
 * </p>
 *
 * @author xl
 * @since 2020-11-24
 */
@RestController
@RequestMapping("/api/order")
@Tag(name = "ORDER - 订单")
@AuthSystem
public class OrderController extends BaseController {

    @Autowired
    private StudyOrderServiceImpl studyOrderService;
    @Autowired
    private OrderTradeDtlServiceImpl orderTradeDtlService;


    @Operation(description = "新增订单-音视频/专栏-C端")
    @PostMapping(value = "/addStudyOrder")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    public ApiResponse<AddStudyOrderResp> addStudyOrder(@RequestBody @Validated AddStudyOrderReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        req.setBuyerCustomerUserId(this.getCurrentCustomerId());
        req.setUserId(this.getCurrentCustomerId());
        return ApiResponse.ok(studyOrderService.addStudyOrder(req));
    }

    @Operation(summary = "订单支付轮询(新)-C端")
    @GetMapping(value = "/orderPayPollingExt")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    public ApiResponse<GetPaymentResultView> orderPayPollingExt(CodeRequest req) {
        return ApiResponse.ok(orderTradeDtlService.getPaymentResult(req));
    }


    @Operation(summary = "取消订单--传交易单号-移动端")
    @PostMapping(value = "/uaCancelOrder")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    public ApiResponse<Boolean> uaCancelOrder(@RequestBody CancelOrderReq req) {
        req.setUserId(this.getCurrentCustomerId());
        return ApiResponse.ok(studyOrderService.cancelOrder(req));
    }

    @Operation(summary = "取消订单--传交易单号")
    @PostMapping(value = "/cancelOrder")
    public ApiResponse<Boolean> cancelOrder(@RequestBody CancelOrderReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(studyOrderService.cancelOrder(req));
    }

    @Operation(summary = "获取所有支付方式")
    @GetMapping(value = "/getPaymentModeList")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    public ApiResponse<List<GetPaymentModeListResp>> getPaymentModeList(BaseRequest req) {
        return ApiResponse.ok(studyOrderService.getPaymentModeList());
    }

    @Operation(summary = "关闭订单--传交易单号")
    @PostMapping(value = "/closeOrder")
    public ApiResponse<Boolean> closeOrder(@RequestBody CloseOrderReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(studyOrderService.closeOrder(req));
    }

    @Operation(summary = "线上课程订单统计接口")
    @PostMapping(value = "/getOnlineOrderTotal")
    public ApiResponse<GetOnlineOrderTotalResp> getOnlineOrderTotal(@RequestBody GetOnlineOrderPageReq req) {
        return ApiResponse.ok(studyOrderService.getOnlineOrderTotal(req));
    }
}