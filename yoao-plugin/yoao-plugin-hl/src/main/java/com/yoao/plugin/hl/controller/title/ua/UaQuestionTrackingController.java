package com.yoao.plugin.hl.controller.title.ua;

import com.volcengine.model.video_aiot.response.IDResponse;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.MobileAuthMode;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.title.req.*;
import com.yoao.plugin.hl.service.title.QuestionTrackingService;
import com.yoao.plugin.hl.vo.title.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author tdd
 * @since 2024-04-02
 */
@RestController
@RequestMapping("/api/ua/question/tracking")
@AuthSystem
@Tag(name = "uaQuestionTracking", description = "移动端-学员问题跟踪")
public class UaQuestionTrackingController extends BaseController {
    @Autowired
    private QuestionTrackingService questionTrackingService;
    @PostMapping(value = "/addQuestionTracking")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "新建问题跟踪")
    public ApiResponse<String> addQuestionTracking(@RequestBody AddQuestionTrackingReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        req.setCustomerUserId(this.getCurrentUserId());
        return ApiResponse.ok(questionTrackingService.addQuestionTracking(req, this.getCurrentUserId()));
    }
    @PostMapping(value = "/updateQuestionTracking")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "修改问题跟踪")
    public ApiResponse<Boolean> updateQuestionTracking(@RequestBody UpdateQuestionTrackingReq req) {
        return ApiResponse.ok(questionTrackingService.updateQuestionTracking(req, this.getCurrentUserId()));
    }
    @PostMapping(value = "/uaQuestionTrackingDetail")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "问题跟踪详情")
    public ApiResponse<UaQuestionTrackingDetailResp> uaQuestionTrackingDetail(@RequestBody UaQuestionTrackingDetailReq req) {
        return ApiResponse.ok(questionTrackingService.uaQuestionTrackingDetail(req,this.getCurrentCustomerCode()));
    }
    @PostMapping(value = "/updateQuestionStatus")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "修改问题状态")
    public ApiResponse<Boolean> updateQuestionStatus(@RequestBody UpdateQuestionStatusReq req) {
        req.setCustomerCode(getCurrentCustomerCode());
        return ApiResponse.ok(questionTrackingService.updateQuestionStatus(req, this.getCurrentUserId()));
    }
    @PostMapping(value = "/QuestionTrackingPageList")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "学员问题跟踪列")
    public ApiResponse<List<QuestionTrackingPageListResp>> questionTrackingPageList(@RequestBody QuestionTrackingPageListReq req) {
        return ApiResponse.ok(questionTrackingService.questionTrackingPageList(req,this.getCurrentCustomerCode()));
    }
    @PostMapping(value = "/myTestQuestionTrackingList")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "我的测试（问题跟踪）")
    public ApiResponse<List<MyTestQuestionTrackingListResp>> myTestQuestionTrackingList(@RequestBody MyTestQuestionTrackingListReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(questionTrackingService.myTestQuestionTrackingList(req));
    }
    @PostMapping(value = "/deleteMyTestQuestionTrackingList")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "删除我的测试（问题跟踪）")
    public ApiResponse<Boolean> deleteMyTestQuestionTrackingList(@RequestBody IDResponse req) {
        return ApiResponse.ok(questionTrackingService.deleteMyTestQuestionTrackingList(req));
    }
    @PostMapping(value = "/checkCustomerIsHaveQuestionTracking")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "校验客户是否拥有问题跟踪")
    public ApiResponse<CheckCustomerIsHaveQuestionTrackingResp> checkCustomerIsHaveQuestionTracking(@RequestBody CheckCustomerIsHaveQuestionTrackingReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(questionTrackingService.checkCustomerIsHaveQuestionTracking(req));
    }
    @PostMapping(value = "/getQuestionTrackingPageByLessonCode")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "根据入口编码查问题跟踪")
    public ApiResponse<List<GetQuestionTrackingPageByLessonCodeResp>> getQuestionTrackingPageByLessonCode(@RequestBody CodeRequest req) {
        return ApiResponse.ok(questionTrackingService.getQuestionTrackingPageByLessonCode(req.getCode()));
    }
    @PostMapping(value = "/checkQuestionTrackingDetailUerLecturer")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "查看问题详情--讲师")
    public ApiResponse<List<CheckQuestionTrackingDetailUerLecturerResp>> checkQuestionTrackingDetailUerLecturer(@RequestBody CheckQuestionTrackingDetailUerLecturerReq req) {
        return ApiResponse.ok(questionTrackingService.checkQuestionTrackingDetailUerLecturer(req));
    }
    @PostMapping(value = "/getCustomerTrackingBoardData")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "获取客户问题看板数据", description = "传课期编码")
    public ApiResponse<GetCustomerTrackingBoardDataResp> getCustomerTrackingBoardData(@RequestBody CodeRequest req) {
        return ApiResponse.ok(questionTrackingService.getCustomerTrackingBoardData(req.getCode()));
    }

    @PostMapping(value = "/getCateQuestionTrackingByLessonCode")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "获取客户问题看板Top10以及词云数据", description = "传课期编码")
    public ApiResponse<GetCustomerTrackingTopAndTermsResp> getCateQuestionTrackingByLessonCode(@RequestBody CodeRequest req) {
        return ApiResponse.ok(questionTrackingService.getCateQuestionTrackingByLessonCode(req.getCode()));
    }
    @PostMapping(value = "/getCustomerAllQuestionByCourseCode")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "获取客户课程相下所有问题", description = "传课程编码")
    public ApiResponse<List<String>> getCustomerAllQuestionByCourseCode(@RequestBody CodeRequest req) {
        return ApiResponse.ok(questionTrackingService.getCustomerAllQuestionByCourseCode(req.getCode(),this.getCurrentCustomerCode()));
    }
    @PostMapping(value = "/appHomePageFillQuestion")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "app首页填写问题")
    public ApiResponse<Boolean> appHomePageFillQuestion(@RequestBody AppHomePageFillQuestionReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(questionTrackingService.appHomePageFillQuestion(req, this.getCurrentUserId()));
    }

}
