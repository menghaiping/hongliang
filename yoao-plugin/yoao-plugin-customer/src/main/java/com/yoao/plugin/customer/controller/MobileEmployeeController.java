package com.yoao.plugin.customer.controller;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.MobileAuthMode;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.customer.dto.mobile.MobileMyCustomersRequest;
import com.yoao.plugin.customer.dto.mobile.MobilePromotionOrdersRequest;
import com.yoao.plugin.customer.service.mobile.MobileEmployeeService;
import com.yoao.plugin.customer.vo.mobile.MobileMyCustomerView;
import com.yoao.plugin.customer.vo.mobile.MobilePromotionOrderView;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.Map;

/**
 * 移动端-员工端控制器。
 * <p>供小程序端员工身份调用，使用 MobileAuthMode.TOKEN 认证。</p>
 */
@RestController
@RequestMapping("/api/mobile/employee")
@AuthSystem(system = AuthSystemType.MOBILE)
public class MobileEmployeeController extends BaseController {

    @Autowired
    private MobileEmployeeService mobileEmployeeService;

    @GetMapping("/my-customers")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "移动端-我的客户分页列表")
    public ApiResponse<PageResult<MobileMyCustomerView>> myCustomers(@Valid MobileMyCustomersRequest request) {
        return ApiResponse.ok(mobileEmployeeService.pageMyCustomers(request, this.getCurrentMobileUser()));
    }

    @GetMapping("/my-customers/count")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "移动端-我的客户各阶段数量统计")
    public ApiResponse<Map<String, Long>> myCustomersCount(@Valid MobileMyCustomersRequest request) {
        return ApiResponse.ok(mobileEmployeeService.countByStage(request, this.getCurrentMobileUser()));
    }


}
