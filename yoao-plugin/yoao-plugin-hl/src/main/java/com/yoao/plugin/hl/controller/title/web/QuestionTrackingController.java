package com.yoao.plugin.hl.controller.title.web;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.entity.BaseEntity;
import com.yoao.boot.excel.util.ExcelUtil;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.title.req.*;
import com.yoao.plugin.hl.service.title.QuestionTrackingService;
import com.yoao.plugin.hl.vo.title.ExportQuestionTrackingCustomerDimensionality;
import com.yoao.plugin.hl.vo.title.ExportQuestionTrackingQuestionDimensionalityListResp;
import com.yoao.plugin.hl.vo.title.QuestionTrackingDetailResp;
import com.yoao.plugin.hl.vo.title.QuestionTrackingPageResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-02 13:10
 **/
@RestController
@RequestMapping("/api/question/tracking")
@AuthSystem
@Tag(name = "questionTracking", description = "学员问题跟踪")
public class QuestionTrackingController extends BaseController {
    @Autowired
    private QuestionTrackingService questionTrackingService;
    @PostMapping(value = "/questionTrackingDetail")
    @Operation(summary = "问题跟踪详情")
    public ApiResponse<QuestionTrackingDetailResp> questionTrackingDetail(@RequestBody QuestionTrackingDetailReq req) {
        return ApiResponse.ok(questionTrackingService.questionTrackingDetail(req));
    }
    @PostMapping(value = "/updateQuestionStatus")
    @Operation(summary = "修改问题状态")
    public ApiResponse<Boolean> updateQuestionStatus(@RequestBody UpdateQuestionStatusReq req) {
        req.setCustomerCode(getCurrentCustomerCode());
        return ApiResponse.ok(questionTrackingService.updateQuestionStatus(req,getCurrentAdminUserId()));
    }
    @PostMapping(value = "/questionTrackingPage")
    @Operation(summary = "问题跟踪列表")
    public ApiResponse<IPage<QuestionTrackingPageResp>> questionTrackingPage(@RequestBody QuestionTrackingPageReq req) {
        return ApiResponse.ok(questionTrackingService.questionTrackingPage(req));
    }
    @PostMapping(value = "/timedUpdateQuestionStatus")
    @Operation(summary = "定时修改问题状态---（已废弃）")
    public ApiResponse<Boolean> timedUpdateQuestionStatus(@RequestBody BaseRequest req) {
        return ApiResponse.ok(questionTrackingService.timedUpdateQuestionStatus(req, getCurrentUserId()));
    }
    @PostMapping(value="/isHaveQuestionTracking")
    @Operation(summary = "校验客户是否拥有问题跟踪")
    public ApiResponse<String> isHaveQuestionTracking(@RequestBody IsHaveQuestionTracking req) {
        return ApiResponse.ok(questionTrackingService.isHaveQuestionTracking(req));
    }
    @PostMapping(value="/lessonNoSubmitTrackingPush")
    @Operation(summary = "推送课期未提交问题的消息")
    public ApiResponse<Boolean> lessonNoSubmitTrackingPush(@RequestBody BaseRequest req) {
        return ApiResponse.ok(questionTrackingService.lessonNoSubmitTrackingPush(req));
    }
    @PostMapping(value="/lessonSubmitTrackingPush")
    @Operation(summary = "推送课期已提交问题的消息")
    public ApiResponse<Boolean> lessonSubmitTrackingPush(@RequestBody BaseRequest req) {
        return ApiResponse.ok(questionTrackingService.lessonSubmitTrackingPush(req));
    }
    @PostMapping(value = "/exportQuestionTrackingCustomerDimensionality")
    @Operation(summary = "问题跟踪列表导出(客户维度)")
    public void exportQuestionTrackingCustomerDimensionality(@RequestBody QuestionTrackingPageReq req, HttpServletResponse response) throws Exception {
        ExcelUtil.exportFun(response, "问题跟踪列表导出(客户维度)", ExportQuestionTrackingCustomerDimensionality.class, questionTrackingService.exportQuestionTrackingCustomerDimensionalityList(req));
    }
    @PostMapping(value = "/exportQuestionTrackingQuestionDimensionality")
    @Operation(summary = "问题跟踪列表导出(问题维度)")
    public void exportQuestionTrackingQuestionDimensionality(@RequestBody QuestionTrackingPageReq req, HttpServletResponse response) throws Exception {
        ExcelUtil.exportFun(response, "问题跟踪列表导出(问题维度)", ExportQuestionTrackingQuestionDimensionalityListResp.class, questionTrackingService.exportQuestionTrackingQuestionDimensionalityList(req));
    }
}
