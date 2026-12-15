package com.yoao.plugin.customer.controller;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.MobileAuthMode;
import com.yoao.boot.common.*;
import com.yoao.boot.excel.util.ExcelUtil;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.customer.dto.customer.CustomerPageRequest;
import com.yoao.plugin.customer.dto.customer.CustomerSaveOrUpdateRequest;
import com.yoao.plugin.customer.dto.mobile.CustomerInfoUpdateRequest;
import com.yoao.plugin.customer.service.customer.CustomerDomainService;
import com.yoao.plugin.customer.vo.customer.CustomerDetailView;
import com.yoao.plugin.customer.vo.customer.CustomerExportView;
import com.yoao.plugin.customer.vo.customer.CustomerView;
import com.yoao.plugin.customer.vo.customer.UaCustomerInfoView;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customer")
@AuthSystem
@Slf4j
public class CustomerController extends BaseController {

    @Autowired
    private CustomerDomainService customerDomainService;

    @GetMapping("/page")
    @Operation(summary = "分页查询客户")
    //@AuthSystem(login = false,sign = false,timestamp = false)
    public ApiResponse<PageResult<CustomerView>> page(@Valid CustomerPageRequest request) {
        return ApiResponse.ok(customerDomainService.pageCustomers(request));
    }

    @PostMapping("/detail")
    @Operation(summary = "查询客户详情")
    //@AuthSystem(login = false,sign = false,timestamp = false)
    public ApiResponse<CustomerDetailView> detail(@Valid @RequestBody IdRequest request) {
        return ApiResponse.ok(customerDomainService.getDetailView(request.getId()));
    }

    @PostMapping("/create")
    @Operation(summary = "新增客户")
    //@AuthSystem(login = false,sign = false,timestamp = false)
    public ApiResponse<CustomerView> create(@Valid @RequestBody CustomerSaveOrUpdateRequest request) {
        return ApiResponse.ok(customerDomainService.create(request,this.getCurrentAdminUserId()));
    }

    @PutMapping("/update")
    @Operation(summary = "编辑客户")
    //@AuthSystem(login = false,sign = false,timestamp = false)
    public ApiResponse<CustomerView> update(@Valid @RequestBody CustomerSaveOrUpdateRequest request) {
        return ApiResponse.ok(customerDomainService.update(request.getId(), request,
                this.getCurrentAdminUserId()));
    }

    @PostMapping("/delete")
    @Operation(summary = "删除客户")
    //@AuthSystem(login = false,sign = false,timestamp = false)
    public ApiResponse<Boolean> delete(@Valid @RequestBody IdListRequest request) {
        return ApiResponse.ok(customerDomainService.delete(request.getIds(),this.getCurrentAdminUserId()));
    }


    @GetMapping("/getCustomerInfo")
    @Operation(summary = "移动端-查询客户信息")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    public ApiResponse<UaCustomerInfoView> getCustomerInfo(BaseRequest request) {
        return ApiResponse.ok(customerDomainService.getCustomerInfo(this.getCurrentCustomerCode()));
    }

    @PostMapping("/updateCustomerInfo")
    @Operation(summary = "移动端-更新客户信息")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    public ApiResponse<Boolean> updateCustomerInfo(@Valid @RequestBody CustomerInfoUpdateRequest request) {
        return ApiResponse.ok(customerDomainService.updateCustomerInfo(this.getCurrentCustomerCode(), request,
                this.getCurrentCustomerId()));
    }

    @PostMapping("/export")
    @Operation(summary = "导出客户列表")
    public void export(@Valid @RequestBody CustomerPageRequest request, HttpServletResponse response) throws Exception {
        ExcelUtil.exportFun(response, "客户信息", CustomerExportView.class, customerDomainService.exportCustomers(request));
    }

}
