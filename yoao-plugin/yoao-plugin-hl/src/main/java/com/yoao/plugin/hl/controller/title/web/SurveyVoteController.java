package com.yoao.plugin.hl.controller.title.web;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.entity.BaseEntity;
import com.yoao.boot.excel.util.ExcelUtil;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.title.req.*;
import com.yoao.plugin.hl.service.title.SurveyVoteService;
import com.yoao.plugin.hl.vo.title.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * @author tdd
 * @data 2026/5/14 10:11
 */
@RestController
@RequestMapping("/api/survey/vote")
@AuthSystem
@Tag(name = "surveyVote", description = "调研问卷管理")
public class SurveyVoteController extends BaseController {
    @Autowired
    private SurveyVoteService surveyVoteService;
    @PostMapping(value = "/createSurveyVote")
    @Operation(summary = "创建调研问卷")
    public ApiResponse<Boolean> createSurveyVote(@RequestBody CreateSurveyVoteReq req) {
        return ApiResponse.ok(surveyVoteService.createSurveyVote(req,getCurrentAdminUserId()));
    }
    @PostMapping(value = "/updateSurveyVote")
    @Operation(summary = "修改调研问卷")
    public ApiResponse<Boolean> updateSurveyVote(@RequestBody UpdateSurveyVoteReq req) {
        return ApiResponse.ok(surveyVoteService.updateSurveyVote(req,getCurrentAdminUserId()));
    }
    @PostMapping(value = "/surveyVotePage")
    @Operation(summary = "调研问卷列表")
    public ApiResponse<IPage<SurveyVotePageResp>> surveyVotePage(@RequestBody SurveyVotePageReq req) {
        return ApiResponse.ok(surveyVoteService.surveyVotePage(req));
    }
    @PostMapping(value = "/updateSurveyVoteStatus")
    @Operation(summary = "修改调研问卷状态")
    public ApiResponse<Boolean> updateSurveyVoteStatus(@RequestBody UpdateSurveyVoteStatusReq req) {
        return ApiResponse.ok(surveyVoteService.updateSurveyVoteStatus(req,getCurrentAdminUserId()));
    }
    @PostMapping(value = "/deleteSurveyVote")
    @Operation(summary = "删除调研问卷")
    public ApiResponse<Boolean> deleteSurveyVote(@RequestBody CodeRequest req) {
        return ApiResponse.ok(surveyVoteService.deleteSurveyVote(req,getCurrentAdminUserId()));
    }
    @PostMapping(value = "/copySurveyVote")
    @Operation(summary = "复制调研问卷")
    public ApiResponse<Boolean> copySurveyVote(@RequestBody CodeRequest req) {
        return ApiResponse.ok(surveyVoteService.copySurveyVote(req,getCurrentAdminUserId()));
    }
    @AuthSystem(sign = false, timestamp = false)
    @PostMapping(value = "/batchImportSurveyVote")
    @Operation(summary = "批量导入调研问卷题目")
    public ApiResponse<BatchImportSurveyVoteResp> batchImportSurveyVote(@RequestParam(value = "file") MultipartFile file) throws IOException {
        List<BatchImportSurveyVoteReq> data = ExcelUtil.importFun(file.getInputStream(),0,1, BatchImportSurveyVoteReq.class);
        return ApiResponse.ok(surveyVoteService.batchImportSurveyVote(data));
    }
    @PostMapping(value = "/downloadTemplateBatchAddTitleUrl")
    @Operation(summary = "下载批量批量添加问题模板地址")
    public void downloadTemplateBatchAddTitleUrl(@RequestBody BaseRequest req, HttpServletResponse response) {
        surveyVoteService.downloadTemplateExchangeFillUrl(req,response);
    }
    @PostMapping(value = "/customerSurveyVoteDtl")
    @Operation(summary = "客户答卷详情")
    public ApiResponse<CustomerSurveyVoteDtlResp> customerSurveyVoteDtl(@RequestBody CustomerSurveyVoteDtlReq req) {
        return ApiResponse.ok(surveyVoteService.customerSurveyVoteDtl(req));
    }
    @PostMapping(value = "/customerVoteStatsPage")
    @Operation(summary = "客户调研问卷统计列表")
    public ApiResponse<IPage<CustomerVoteStatsResp>> customerVoteStatsPage(@RequestBody CustomerVoteStatsPageReq req) {
        return ApiResponse.ok(surveyVoteService.customerVoteStatsPage(req));
    }
    @PostMapping(value = "/exportCustomerVoteData")
    @Operation(summary = "导出客户调研问卷统计数据")
    public void exportCustomerVoteData(@RequestBody CustomerVoteStatsPageReq req, HttpServletResponse response) throws Exception {
        List<ExportCustomerVoteDataResp> exportData = surveyVoteService.exportCustomerVoteData(req);
        ExcelUtil.exportFun(response, "客户调研问卷统计", ExportCustomerVoteDataResp.class, exportData);
    }
    @PostMapping(value = "/getSurveyVoteDetail")
    @Operation(summary = "调研问卷详情")
    public ApiResponse<SurveyVoteDetailResp> getSurveyVoteDetail(@RequestBody CodeRequest req) {
        return ApiResponse.ok(surveyVoteService.getSurveyVoteDetail(req));
    }
    @PostMapping(value = "/getSurveyVotePosterUrl")
    @Operation(summary = "获取海报配图")
    public ApiResponse<GetSurveyVotePosterUrlResp> getSurveyVotePosterUrl(@RequestBody GetSurveyVotePosterUrlReq req) {
        return ApiResponse.ok(surveyVoteService.getSurveyVotePosterUrl(req));
    }
}
