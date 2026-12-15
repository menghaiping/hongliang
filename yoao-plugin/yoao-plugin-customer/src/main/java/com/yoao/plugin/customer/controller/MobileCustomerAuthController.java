package com.yoao.plugin.customer.controller;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.MobileAuthMode;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.plugin.customer.dto.mobile.*;
import com.yoao.plugin.customer.service.mobile.MobileCustomerAuthService;
import com.yoao.plugin.customer.vo.mobile.MobileCustomerProfileView;
import com.yoao.plugin.customer.vo.mobile.MobileLoginResponse;
import com.yoao.plugin.customer.vo.mobile.MobileSmsCodeSendView;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 移动端客户认证控制器。
 */
@RestController
@RequestMapping("/api/mobile/auth")
@AuthSystem(system = AuthSystemType.MOBILE)
public class MobileCustomerAuthController {

    @Autowired
    private MobileCustomerAuthService mobileCustomerAuthService;

    /**
     * 发送移动端短信验证码。
     */
    @PostMapping("/sms-code/send")
    @AuthSystem(system = AuthSystemType.MOBILE, login = false, sign = false, timestamp = false)
    @Operation(summary = "发送移动端短信验证码")
    public ApiResponse<MobileSmsCodeSendView> sendSmsCode(@Valid @RequestBody MobileSmsCodeSendRequest request) {
        return ApiResponse.ok(mobileCustomerAuthService.sendSmsCode(request));
    }

    /**
     * 短信验证码登录。
     */
    @PostMapping("/login/sms-code")
    @AuthSystem(system = AuthSystemType.MOBILE, login = false, sign = false, timestamp = false)
    @Operation(summary = "移动端短信验证码登录")
    public ApiResponse<MobileLoginResponse> loginBySmsCode(@Valid @RequestBody MobileSmsCodeLoginRequest request) {
        return ApiResponse.ok(mobileCustomerAuthService.loginBySmsCode(request));
    }

    /**
     * 微信小程序静默登录。
     */
    @PostMapping("/login/wechat-mini/silent")
    @AuthSystem(system = AuthSystemType.MOBILE, login = false, sign = false, timestamp = false)
    @Operation(summary = "微信小程序静默登录")
    public ApiResponse<MobileLoginResponse> loginByWechatSilent(@Valid @RequestBody WechatSilentLoginRequest request) {
        return ApiResponse.ok(mobileCustomerAuthService.loginByWechatSilent(request));
    }

    /**
     * 微信小程序手机号授权登录。
     */
    @PostMapping("/login/wechat-mini/phone")
    @AuthSystem(system = AuthSystemType.MOBILE, login = false, sign = false, timestamp = false)
    @Operation(summary = "微信小程序手机号授权登录")
    public ApiResponse<MobileLoginResponse> authorizeWechatPhone(@Valid @RequestBody WechatPhoneAuthorizeRequest request) {
        return ApiResponse.ok(mobileCustomerAuthService.authorizeWechatPhone(request));
    }

    /**
     * 刷新移动端访问令牌。
     */
    @PostMapping("/refresh")
    @AuthSystem(system = AuthSystemType.MOBILE, login = false, sign = false, timestamp = false)
    @Operation(summary = "刷新移动端访问令牌")
    public ApiResponse<MobileLoginResponse> refresh(@Valid @RequestBody MobileRefreshTokenRequest request) {
        return ApiResponse.ok(mobileCustomerAuthService.refresh(request.getRefresh()));
    }

    /**
     * 根据 token 获取当前客户信息。
     */
    @GetMapping("/me")
    @AuthSystem(system = AuthSystemType.MOBILE, modes = MobileAuthMode.TOKEN, sign = false)
    @Operation(summary = "获取当前客户信息")
    public ApiResponse<MobileCustomerProfileView> me() {
        return ApiResponse.ok(mobileCustomerAuthService.currentCustomerProfile());
    }

    /**
     * 获取当前客户测试信息。
     */
    @GetMapping("/test")
    @AuthSystem(login = false, sign = false)
    @Operation(summary = "获取当前客户测试信息")
    public ApiResponse<String> profile() {
        return ApiResponse.ok(CodeGenerator.DEFAULT_SHORT_CODE.getShortCode());
    }

}