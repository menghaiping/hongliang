package com.yoao.plugin.customer.controller;

import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.IdRequest;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.plugin.customer.dto.customer.CustomerSubscriptionPageRequest;
import com.yoao.plugin.customer.dto.customer.CustomerSubscriptionSaveRequest;
import com.yoao.plugin.customer.service.customer.CustomerSubscriptionDomainService;
import com.yoao.plugin.customer.vo.customer.CustomerSubscriptionView;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/crm/customer-subscriptions")
@AuthSystem
public class CustomerSubscriptionController {

    @Autowired
    private CustomerSubscriptionDomainService customerSubscriptionDomainService;

    @GetMapping
    @Operation(summary = "分页查询客户订阅")
    public ApiResponse<PageResult<CustomerSubscriptionView>> page(@Valid CustomerSubscriptionPageRequest request) {
        return ApiResponse.ok(customerSubscriptionDomainService.page(
            request.getPageNum(),
            request.getPageSize(),
            request.getCustomerCode(),
            request.getProvider(),
            request.getPlatform(),
            request.getSource(),
            request.getOpenid(),
            request.getUnionId(),
            request.getPhoneNumber()));
    }

    @PostMapping("/detail")
    @Operation(summary = "查询客户订阅详情")
    public ApiResponse<CustomerSubscriptionView> detail(@Valid @RequestBody IdRequest request) {
        return ApiResponse.ok(customerSubscriptionDomainService.getView(request.getId()));
    }

    @PostMapping
    @Operation(summary = "新增客户订阅")
    public ApiResponse<CustomerSubscriptionView> create(@Valid @RequestBody CustomerSubscriptionSaveRequest request) {
        return ApiResponse.ok(customerSubscriptionDomainService.create(request));
    }

    @PutMapping
    @Operation(summary = "编辑客户订阅")
    public ApiResponse<CustomerSubscriptionView> update(@Valid @RequestBody CustomerSubscriptionSaveRequest request) {
        return ApiResponse.ok(customerSubscriptionDomainService.update(request.getId(), request));
    }

    @PostMapping("/delete")
    @Operation(summary = "删除客户订阅")
    public ApiResponse<Void> delete(@Valid @RequestBody IdRequest request) {
        customerSubscriptionDomainService.delete(request.getId());
        return ApiResponse.ok("deleted", null);
    }
}
