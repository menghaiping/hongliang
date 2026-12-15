package com.yoao.plugin.hl.controller.customer;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.MobileAuthMode;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.common.IdRequest;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.excel.util.ExcelUtil;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.customer.CustomerExtendSaveRequest;
import com.yoao.plugin.hl.dto.customer.CustomerPageRequest;
import com.yoao.plugin.hl.service.customer.CustomerExtendDomainService;
import com.yoao.plugin.hl.vo.customer.CustomerDetailView;
import com.yoao.plugin.hl.vo.customer.CustomerExportView;
import com.yoao.plugin.hl.vo.customer.CustomerPageView;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customerExtend")
@AuthSystem
public class CustomerExtendController extends BaseController {

    @Autowired
    private CustomerExtendDomainService customerextendDomainService;


    @GetMapping("/getCampus")
    @Operation(summary = "查询客户业务数据拓展表详情")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    public ApiResponse<String> getCampus(BaseRequest request) {
        return ApiResponse.ok(customerextendDomainService.getCampus(this.getCurrentCustomerCode()));
    }

    @PostMapping("/updateCampus")
    @Operation(summary = "修改客户业务数据拓展表")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    public ApiResponse<String> update(@Valid @RequestBody CustomerExtendSaveRequest request) {
        return ApiResponse.ok(customerextendDomainService.update(request, this.getCurrentCustomerCode(), this.getCurrentCustomerId()));
    }

    @PostMapping("/customerExport")
    @Operation(summary = "学员信息导出")
    public void export(@RequestBody CustomerPageRequest req, HttpServletResponse response) throws Exception {
        // 限制导出数量
        req.setPageSize(Math.min(req.getPageSize(), 10000));
        ExcelUtil.exportFun(response, "客户信息", CustomerExportView.class, customerextendDomainService.exportCustomerList(req));
    }

    @PostMapping("/customerPage")
    @Operation(summary = "学员列表分页查询")
    public ApiResponse<PageResult<CustomerPageView>> customerPage(@RequestBody CustomerPageRequest request) {
        return ApiResponse.ok(customerextendDomainService.pageStudents(request, this.getCurrentAdminUserId()));
    }

    @GetMapping("/customerDetail")
    @Operation(summary = "查询学员详情")
    public ApiResponse<CustomerDetailView> detail(@Valid IdRequest request) {
        return ApiResponse.ok(customerextendDomainService.getDetailView(request.getId()));
    }

}
