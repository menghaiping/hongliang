package com.yoao.plugin.hl.controller.title.ua;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.MobileAuthMode;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.title.req.*;
import com.yoao.plugin.hl.service.title.SurveyVoteService;
import com.yoao.plugin.hl.vo.title.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author tdd
 * @data 2026/5/20 17:39
 */
@RestController
@RequestMapping("/api/ua/survey/vote")
@AuthSystem
@Tag(name = "uaSurveyVote", description = "移动端-调研问卷管理")
public class UaSurveyController extends BaseController {
    @Autowired
    private SurveyVoteService surveyVoteService;
    @PostMapping(value = "/beginSurveyVote")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "开始答卷")
    public ApiResponse<BeginSurveyVoteResp> beginSurveyVote(@RequestBody BeginSurveyVoteReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(surveyVoteService.beginSurveyVote(req,getCurrentUserId()));
    }
    @PostMapping(value = "/submitSurveyVote")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "提交答卷")
    public ApiResponse<Boolean> submitSurveyVote(@RequestBody SubmitSurveyVoteReq req) {
        return ApiResponse.ok(surveyVoteService.submitSurveyVote(req, getCurrentUserId()));
    }
    @PostMapping(value = "/uaCustomerSurveyVoteDtl")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "客户答卷详情")
    public ApiResponse<CustomerSurveyVoteDtlResp> uaCustomerSurveyVoteDtl(@RequestBody CustomerSurveyVoteDtlReq req) {
        return ApiResponse.ok(surveyVoteService.customerSurveyVoteDtl(req));
    }
    @PostMapping(value = "/aiTrim")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "AI整理")
    public ApiResponse<String> aiTrim(@RequestBody AiTrimReq req) {
        return ApiResponse.ok(surveyVoteService.aiTrim(req));
    }
    @PostMapping(value = "/deleteCustomerSurveyVote")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "删除客户调研问卷记录")
    public ApiResponse<Boolean> deleteCustomerSurveyVote(@RequestBody CodeRequest req) {
        return ApiResponse.ok(surveyVoteService.deleteCustomerSurveyVote(req, getCurrentUserId()));
    }
    @PostMapping(value = "/surveyVoteShareInfo")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "获取调研问卷分享信息", description = "传调研问卷版本编码")
    public ApiResponse<SurveyVoteShareInfoResp> surveyVoteShareInfo(@RequestBody CodeRequest req) {
        return ApiResponse.ok(surveyVoteService.surveyVoteShareInfo(req));
    }
}
