package com.yoao.plugin.system.controller;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.common.ApiResponse;
import com.yoao.plugin.system.dto.AppSecretLoginRequest;
import com.yoao.plugin.system.dto.ForgotPasswordResetRequest;
import com.yoao.plugin.system.dto.LoginRequest;
import com.yoao.plugin.system.dto.RefreshTokenRequest;
import com.yoao.plugin.system.dto.SendSmsCodeRequest;
import com.yoao.plugin.system.dto.SendEmailCodeRequest;
import com.yoao.plugin.system.dto.SmsCodeLoginRequest;
import com.yoao.plugin.system.service.AuthService;
import com.yoao.plugin.system.service.CaptchaService;
import com.yoao.plugin.system.vo.*;
import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@AuthSystem
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private CaptchaService captchaService;

    @GetMapping("/captcha")
    @AuthSystem(login = false, sign = false, timestamp = false)
    @Operation(summary = "获取登录图形验证码")
    public ApiResponse<CaptchaResponse> captcha(jakarta.servlet.http.HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        return ApiResponse.ok(captchaService.create());
    }

    @PostMapping("/login")
    @AuthSystem(login = false, sign = false, timestamp = false)
    @Operation(summary = "账号密码登录")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @PostMapping("/sms-code/send")
    @AuthSystem(login = false, sign = false, timestamp = false)
    @Operation(summary = "发送短信验证码")
    public ApiResponse<SmsCodeSendResponse> sendSmsCode(@Valid @RequestBody SendSmsCodeRequest request) {
        return ApiResponse.ok(authService.sendSmsCode(request.getPhone()));
    }

    @PostMapping("/email-code/send")
    @AuthSystem(login = false, sign = false, timestamp = false)
    @Operation(summary = "发送邮箱验证码")
    public ApiResponse<EmailCodeSendResponse> sendEmailCode(@Valid @RequestBody SendEmailCodeRequest request) {
        return ApiResponse.ok(authService.sendEmailCode(request.getEmail()));
    }

    @PostMapping("/password/forgot/reset")
    @AuthSystem(login = false, sign = false, timestamp = false)
    @Operation(summary = "邮箱验证码重置密码")
    public ApiResponse<Void> resetPasswordByEmailCode(@Valid @RequestBody ForgotPasswordResetRequest request) {
        authService.resetPasswordByEmailCode(request);
        return ApiResponse.ok("reset", null);
    }

    @PostMapping("/login/sms-code")
    @AuthSystem(login = false, sign = false, timestamp = false)
    @Operation(summary = "短信验证码登录")
    public ApiResponse<LoginResponse> loginBySmsCode(@Valid @RequestBody SmsCodeLoginRequest request) {
        return ApiResponse.ok(authService.loginBySmsCode(request));
    }

    @PostMapping("/login/app-secret")
    @AuthSystem(login = false, sign = false, timestamp = false)
    @Operation(summary = "应用密钥登录")
    public ApiResponse<LoginResponse> loginByAppSecret(@Valid @RequestBody AppSecretLoginRequest request) {
        return ApiResponse.ok(authService.loginByAppSecret(request));
    }

    @PostMapping("/refresh")
    @AuthSystem(login = false, sign = false, timestamp = false)
    @Operation(summary = "刷新访问令牌")
    public ApiResponse<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ApiResponse.ok(authService.refresh(request.getRefresh()));
    }

    @GetMapping("/me")
    @Operation(summary = "获取当前登录用户")
    public ApiResponse<CurrentUserResponse> me() {
        return ApiResponse.ok(authService.currentUser());
    }

    @GetMapping("/app-clients")
    @AuthSystem(login = false, sign = false, timestamp = false)
    @Operation(summary = "获取可登录应用客户端")
    public ApiResponse<List<AppClientView>> appClients() {
        return ApiResponse.ok(authService.appClients());
    }

    @GetMapping("/checkToken")
    @Operation(summary = "校验token")
    @AuthSystem(sign = false)
    public ApiResponse<CurrentUserResponse> checkToken() {
        return ApiResponse.ok(authService.currentUser());
    }
}
