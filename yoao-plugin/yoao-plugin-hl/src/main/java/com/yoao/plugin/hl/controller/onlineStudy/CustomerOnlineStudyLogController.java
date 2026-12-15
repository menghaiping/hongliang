package com.yoao.plugin.hl.controller.onlineStudy;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.excel.util.ExcelUtil;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.onlineStudy.GetCustomerOnlineStudyLogPageReq;
import com.yoao.plugin.hl.dto.onlineStudy.ManualOpenOnlineStudyEquityReq;
import com.yoao.plugin.hl.dto.onlineStudy.UpdateCustomerOnlineStudyLogRemarkReq;
import com.yoao.plugin.hl.service.onlineStudy.CustomerOnlineStudyLogService;
import com.yoao.plugin.hl.dto.onlineStudy.ManualCloseOnlineStudyEquityReq;
import com.yoao.plugin.hl.vo.onlineStudy.ExportCustomerOnlineStudyLogResp;
import com.yoao.plugin.hl.vo.onlineStudy.GetCustomerOnlineStudyLogPageResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * <p>
 * 客户线上学习操作日志 前端控制器
 * </p>
 *
 * @since 2026-10-12
 */
@RestController
@RequestMapping("/api/onlineStudy")
@Tag(name = "STUDY - 客户线上学习操作日志")
@Slf4j
public class CustomerOnlineStudyLogController extends BaseController {

    @Autowired
    private CustomerOnlineStudyLogService customerOnlineStudyLogService;

    @Operation(summary = "手动操作线上课程权限列表")
    @PostMapping(value = "/getCustomerOnlineStudyLogPage")
    public ApiResponse<IPage<GetCustomerOnlineStudyLogPageResp>> getCustomerOnlineStudyLogPage(@RequestBody GetCustomerOnlineStudyLogPageReq req) {
        return ApiResponse.ok(customerOnlineStudyLogService.getManualOperationPage(req));
    }

    @Operation(summary = "手动开通线上课程权限")
    @PostMapping(value = "/manualOpenOnlineStudyEquity")
    public ApiResponse<Boolean> manualOpenOnlineStudyEquity(@RequestBody ManualOpenOnlineStudyEquityReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(customerOnlineStudyLogService.manualOpenEquity(req));
    }

    @Operation(summary = "手动关闭线上课程权限")
    @PostMapping(value = "/manualCloseOnlineStudyEquity")
    public ApiResponse<Boolean> manualCloseOnlineStudyEquity(@RequestBody ManualCloseOnlineStudyEquityReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(customerOnlineStudyLogService.manualCloseEquity(req));
    }

    @Operation(summary = "编辑线上课程权限操作日志备注")
    @PostMapping(value = "/updateCustomerOnlineStudyLogRemark")
    public ApiResponse<Boolean> updateCustomerOnlineStudyLogRemark(@RequestBody UpdateCustomerOnlineStudyLogRemarkReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(customerOnlineStudyLogService.updateRemark(req));
    }
    @Operation(summary = "导出线上课程权限操作日志")
    @PostMapping(value = "/exportCustomerOnlineStudyLogPage")
    public void exportCustomerOnlineStudyLogPage(@RequestBody GetCustomerOnlineStudyLogPageReq req, HttpServletResponse response) throws Exception {
        List<ExportCustomerOnlineStudyLogResp> exportList = customerOnlineStudyLogService.exportCustomerOnlineStudyLogList(req);
        ExcelUtil.exportFun(response, "线上课程权限操作日志", ExportCustomerOnlineStudyLogResp.class, exportList);
    }
}
