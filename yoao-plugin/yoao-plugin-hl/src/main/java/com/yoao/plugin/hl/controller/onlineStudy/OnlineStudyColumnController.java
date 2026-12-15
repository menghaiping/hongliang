package com.yoao.plugin.hl.controller.onlineStudy;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.MobileAuthMode;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.entity.BaseEntity;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.onlineStudy.*;
import com.yoao.plugin.hl.entity.onlineStudy.OnlineStudyEntity;
import com.yoao.plugin.hl.service.onlineStudy.CustomerOnlineStudyLearnService;
import com.yoao.plugin.hl.service.onlineStudy.OnlineStudyColumnServiceImpl;
import com.yoao.plugin.hl.vo.onlineStudy.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * <p>
 * 线上学习专栏 前端控制器
 * </p>
 *
 * @author xl
 * @since 2020-09-14
 */
@RestController
@RequestMapping("/api/onlineStudyColumn")
@Tag(name = "STUDY - 线上课程专栏")
public class OnlineStudyColumnController extends BaseController {
    @Autowired
    private OnlineStudyColumnServiceImpl onlineStudyColumnService;
    @Autowired
    private CustomerOnlineStudyLearnService customerOnlineStudyLearnService;


    @Operation(summary = "新增线上课程---专栏")
    @PostMapping(value = "/addStudyOnlineColumn")
    public ApiResponse<Long> addStudyOnlineColumn(@RequestBody @Valid AddOnlineStudyColumnReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        OnlineStudyEntity onlineStudyDO = onlineStudyColumnService.addStudyOnlineColumn(req, this.getCurrentAdminUserId(), this.getCurrentAdminUser().getCustomerCode());
        return ApiResponse.ok(onlineStudyDO.getId());
    }


    @Operation(summary = "获取线上课程详情---专栏--修改页", description = "线上课程")
    @GetMapping(value = "/getStudyOnlineColumnForEdit")
    public ApiResponse<GetOnlineStudyColumnForEditView> getStudyOnlineColumnForEdit(CodeRequest req) {
        req.setUserId(this.getCurrentAdminUserId());
        GetOnlineStudyColumnForEditView resp = onlineStudyColumnService.getOnlineStudyColumnForEdit(req.getCode());
        return ApiResponse.ok(resp);
    }

    @Operation(summary = "修改线上课程---专栏")
    @PutMapping(value = "/updateStudyOnlineColumn")
    public ApiResponse<String> updateStudyOnlineColumn(@RequestBody @Valid UpdateOnlineStudyColumnReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        onlineStudyColumnService.updateStudyOnlineColumn(req, this.getCurrentAdminUserId(), this.getCurrentAdminUser().getCustomerCode());
        return ApiResponse.ok(req.getCode());
    }


    @Operation(summary = "获取线上课程详情---专栏--组合配置")
    @GetMapping(value = "/getOnlineStudyCombDetail")
    public ApiResponse<GetOnlineStudyCombDetailView> getOnlineStudyCombDetail(CodeRequest req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(onlineStudyColumnService.getOnlineStudyCombDetail(req.getCode()));
    }
    @Operation(summary = "设置是否前置")
    @PostMapping(value = "/setIsPreposition")
    public ApiResponse<Boolean> setIsPreposition(@RequestBody SetIsPrepositionReq req) {
        return ApiResponse.ok(onlineStudyColumnService.setIsPreposition(req));
    }

    @Operation(summary = "置顶最大排序")
    @PostMapping(value = "/prepositionMaxSort")
    public ApiResponse<Integer> prepositionMaxSort(@RequestBody BaseRequest req) {
        return ApiResponse.ok(onlineStudyColumnService.prepositionMaxSort());
    }
    @Operation(summary = "获取未绑定专栏音视频", description = "获取未绑定专栏音视频")
    @PostMapping(value = "/getNotBindColumnOnlineStudyPage")
    public ApiResponse<IPage<GetNotBindColumnOnlineStudyPageResp>> getNotBindColumnOnlineStudyPage(@RequestBody GetNotBindColumnOnlineStudyReq req) {
        return ApiResponse.ok(onlineStudyColumnService.getNotBindColumnOnlineStudyPage(req));
    }

    // ===================================================移动端接口====================================================



    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "保存客户学习记录")
    @PostMapping(value = "/saveCustomerOnlineStudyRecord")
    public ApiResponse<Boolean> saveCustomerOnlineStudyRecord(@RequestBody SaveCustomerOnlineStudyRecordReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        req.setCustomerUserId(this.getCurrentMobileUserId());
        return ApiResponse.ok(customerOnlineStudyLearnService.saveCustomerOnlineStudyRecord(req));
    }


    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @PostMapping(value = "/getCustomerOnlineStudyColumnTabs")
    @Operation(summary = "移动端-专栏列表（学科页签）", description = "存在上架专栏的学科，学科下无内容不返回")
    public ApiResponse<List<GetCustomerOnlineStudyColumnTabResp>> getCustomerOnlineStudyColumnTabs(@RequestBody BaseRequest req) {
        return ApiResponse.ok(onlineStudyColumnService.getCustomerOnlineStudyColumnTabs());
    }


    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "专栏列表")
    @PostMapping(value = "/getCustomerOnlineStudyColumnPage")
    public ApiResponse<IPage<GetCustomerOnlineStudyColumnPageResp>> getCustomerOnlineStudyColumnPage(@RequestBody GetCustomerOnlineStudyColumnPageReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(onlineStudyColumnService.getCustomerOnlineStudyColumnPage(req));
    }


    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "移动端-我的课程（专栏）", description = "客户已开通且有效的专栏权益")
    @PostMapping(value = "/getMyOnlineStudyColumnPage")
    public ApiResponse<List<GetMyOnlineStudyColumnPageResp>> getMyOnlineStudyColumnPage(@RequestBody GetMyOnlineStudyColumnPageReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(onlineStudyColumnService.getMyOnlineStudyColumnPage(req));
    }

    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "移动端-正在学习（专栏）", description = "客户学习过的专栏（分页）")
    @PostMapping(value = "/getLearningOnlineStudyColumnList")
    public ApiResponse<List<GetLearningOnlineStudyColumnResp>> getLearningOnlineStudyColumnList(@RequestBody GetLearningOnlineStudyColumnReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(onlineStudyColumnService.getLearningOnlineStudyColumnList(req));
    }

    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "移动端-专栏详情")
    @PostMapping(value = "/getCustomerOnlineStudyColumnDetail")
    public ApiResponse<GetCustomerOnlineStudyColumnDetailResp> getCustomerOnlineStudyColumnDetail(@RequestBody GetCustomerOnlineStudyColumnDetailReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(onlineStudyColumnService.getCustomerOnlineStudyColumnDetail(req));
    }

    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "移动端-课程播放信息")
    @PostMapping(value = "/getOnlineStudyPlayInfo")
    public ApiResponse<GetOnlineStudyPlayInfoResp> getOnlineStudyPlayInfo(@RequestBody GetOnlineStudyPlayInfoReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(onlineStudyColumnService.getOnlineStudyPlayInfo(req));
    }

    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "移动端-收藏线上课程")
    @PostMapping(value = "/collectOnlineStudy")
    public ApiResponse<Boolean> collectOnlineStudy(@RequestBody CollectOnlineStudyReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        req.setCustomerUserId(this.getCurrentMobileUserId());
        return ApiResponse.ok(onlineStudyColumnService.collectOnlineStudy(req));
    }

    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "移动端-取消收藏线上课程")
    @PostMapping(value = "/cancelCollectOnlineStudy")
    public ApiResponse<Boolean> cancelCollectOnlineStudy(@RequestBody CollectOnlineStudyReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        req.setCustomerUserId(this.getCurrentMobileUserId());
        return ApiResponse.ok(onlineStudyColumnService.cancelCollectOnlineStudy(req));
    }

    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "移动端-我的收藏（专栏）", description = "客户收藏的专栏，按收藏时间倒序")
    @PostMapping(value = "/getMyCollectOnlineStudyColumnPage")
    public ApiResponse<List<GetMyCollectOnlineStudyColumnPageResp>> getMyCollectOnlineStudyColumnPage(@RequestBody GetMyCollectOnlineStudyColumnPageReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(onlineStudyColumnService.getMyCollectOnlineStudyColumnPage(req));
    }

    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "移动端-学习总时长")
    @PostMapping(value = "/getMyOnlineStudyTotalDuration")
    public ApiResponse<GetMyOnlineStudyTotalDurationResp> getMyOnlineStudyTotalDuration(@RequestBody GetMyOnlineStudyTotalDurationReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(onlineStudyColumnService.getMyOnlineStudyTotalDuration(req));
    }

    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "移动端-我的订单列表", description = "客户购买的线上课程订单，按下单时间倒序")
    @PostMapping(value = "/getMyOrderPage")
    public ApiResponse<List<GetMyOrderPageResp>> getMyOrderPage(@RequestBody GetMyOrderPageReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(onlineStudyColumnService.getMyOrderPage(req));
    }

    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "移动端-我的订单详情", description = "客户购买的线上课程订单详情")
    @PostMapping(value = "/getMyOrderDetail")
    public ApiResponse<GetMyOrderDetailResp> getMyOrderDetail(@RequestBody @Valid GetMyOrderDetailReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(onlineStudyColumnService.getMyOrderDetail(req));
    }
}
