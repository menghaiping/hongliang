package com.yoao.plugin.customer.controller;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.MobileAuthMode;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.customer.dto.mobile.MobileCustomerReferralRequest;
import com.yoao.plugin.customer.service.mobile.MobileCustomerService;
import com.yoao.plugin.customer.vo.mobile.MobileCustomerReferralView;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/**
 * 移动端-客户（学员）端控制器。
 * <p>供小程序端客户身份调用，使用 MobileAuthMode.TOKEN 认证。</p>
 */
@RestController
@RequestMapping("/api/mobile/customer")
@AuthSystem(system = AuthSystemType.MOBILE)
public class MobileCustomerController extends BaseController {

    @Autowired
    private MobileCustomerService mobileCustomerService;

    @GetMapping("/my-customers")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "移动端-我的客户（推广拉新）分页列表")
    public ApiResponse<PageResult<MobileCustomerReferralView>> myCustomers(@Valid MobileCustomerReferralRequest request) {
        return ApiResponse.ok(mobileCustomerService.pageMyReferrals(request, this.getCurrentMobileUser()));
    }

    @GetMapping("/my-customers/count")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "移动端-我的客户（推广拉新）总数统计")
    public ApiResponse<Long> myCustomersCount(@Valid MobileCustomerReferralRequest request) {
        return ApiResponse.ok(mobileCustomerService.countMyReferrals(request, this.getCurrentMobileUser()));
    }


}
