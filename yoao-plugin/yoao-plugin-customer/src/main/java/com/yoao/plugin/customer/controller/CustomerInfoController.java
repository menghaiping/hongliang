package com.yoao.plugin.customer.controller;

import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.plugin.customer.dto.customer.CustomerInfoKeyRequest;
import com.yoao.plugin.customer.dto.customer.CustomerInfoPageRequest;
import com.yoao.plugin.customer.dto.customer.CustomerInfoSaveRequest;
import com.yoao.plugin.customer.service.customer.CustomerInfoDomainService;
import com.yoao.plugin.customer.vo.customer.CustomerInfoView;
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
@RequestMapping("/api/crm/customer-infos")
@AuthSystem
public class CustomerInfoController {

    @Autowired
    private CustomerInfoDomainService customerinfoDomainService;

    @GetMapping
    @Operation(summary = "分页查询客户信息表")
    public ApiResponse<PageResult<CustomerInfoView>> page(@Valid CustomerInfoPageRequest request) {
        return ApiResponse.ok(customerinfoDomainService.page(request.getPageNum(), request.getPageSize(), request));
    }

    @PostMapping("/detail")
    @Operation(summary = "查询客户信息表详情")
    public ApiResponse<CustomerInfoView> detail(@Valid @RequestBody CustomerInfoKeyRequest request) {
        return ApiResponse.ok(customerinfoDomainService.getView(request.getId()));
    }

    @PostMapping
    @Operation(summary = "新增客户信息表")
    public ApiResponse<CustomerInfoView> create(@Valid @RequestBody CustomerInfoSaveRequest request) {
        return ApiResponse.ok(customerinfoDomainService.create(request));
    }

    @PutMapping
    @Operation(summary = "修改客户信息表")
    public ApiResponse<CustomerInfoView> update(@Valid @RequestBody CustomerInfoSaveRequest request) {
        return ApiResponse.ok(customerinfoDomainService.update(request.getId(), request));
    }

    @PostMapping("/delete")
    @Operation(summary = "删除客户信息表")
    public ApiResponse<Void> delete(@Valid @RequestBody CustomerInfoKeyRequest request) {
        customerinfoDomainService.delete(request.getId());
        return ApiResponse.ok("deleted", null);
    }
}
