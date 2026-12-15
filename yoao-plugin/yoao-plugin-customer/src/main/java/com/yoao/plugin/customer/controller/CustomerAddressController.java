package com.yoao.plugin.customer.controller;

import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.plugin.customer.dto.customer.CustomerAddressKeyRequest;
import com.yoao.plugin.customer.dto.customer.CustomerAddressPageRequest;
import com.yoao.plugin.customer.dto.customer.CustomerAddressSaveRequest;
import com.yoao.plugin.customer.service.customer.CustomerAddressDomainService;
import com.yoao.plugin.customer.vo.customer.CustomerAddressView;
import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/crm/customer-addresses")
@AuthSystem
public class CustomerAddressController {

    @Autowired
    private CustomerAddressDomainService customeraddressDomainService;

    @GetMapping
    @Operation(summary = "分页查询客户地址信息表")
    public ApiResponse<PageResult<CustomerAddressView>> page(@Valid CustomerAddressPageRequest request) {
        return ApiResponse.ok(customeraddressDomainService.page(request.getPageNum(), request.getPageSize(), request));
    }

    @PostMapping("/detail")
    @Operation(summary = "查询客户地址信息表详情")
    public ApiResponse<CustomerAddressView> detail(@Valid @RequestBody CustomerAddressKeyRequest request) {
        return ApiResponse.ok(customeraddressDomainService.getView(request.getId()));
    }

    @PostMapping
    @Operation(summary = "新增客户地址信息表")
    public ApiResponse<CustomerAddressView> create(@Valid @RequestBody CustomerAddressSaveRequest request) {
        return ApiResponse.ok(customeraddressDomainService.create(request));
    }

    @PutMapping
    @Operation(summary = "修改客户地址信息表")
    public ApiResponse<CustomerAddressView> update(@Valid @RequestBody CustomerAddressSaveRequest request) {
        return ApiResponse.ok(customeraddressDomainService.update(request.getId(), request));
    }

    @GetMapping("/list")
    @Operation(summary = "根据客户编码查询地址列表")
    public ApiResponse<List<CustomerAddressView>> listByCustomerCode(@RequestParam("customerCode") String customerCode) {
        return ApiResponse.ok(customeraddressDomainService.listByCustomerCode(customerCode));
    }

    @PostMapping("/delete")
    @Operation(summary = "删除客户地址信息表")
    public ApiResponse<Void> delete(@Valid @RequestBody CustomerAddressKeyRequest request) {
        customeraddressDomainService.delete(request.getId());
        return ApiResponse.ok("deleted", null);
    }
}
