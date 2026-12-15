package com.yoao.plugin.hl.controller.customer;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.MobileAuthMode;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.customer.CustomerMessageSubscriptionSaveRequest;
import com.yoao.plugin.hl.service.customer.CustomerMessageSubscriptionDomainService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customerMessageSubscription")
@AuthSystem
public class CustomerMessageSubscriptionController extends BaseController {

    @Autowired
    private CustomerMessageSubscriptionDomainService customermessagesubscriptionDomainService;

    @PostMapping("/miniCreate")
    @Operation(summary = "新增客户消息订阅表")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    public ApiResponse<Boolean> create(@Valid @RequestBody CustomerMessageSubscriptionSaveRequest request) {
        return ApiResponse.ok(customermessagesubscriptionDomainService.create(request, this.getCurrentCustomerCode(),
                this.getCurrentCustomerId()));
    }


}
