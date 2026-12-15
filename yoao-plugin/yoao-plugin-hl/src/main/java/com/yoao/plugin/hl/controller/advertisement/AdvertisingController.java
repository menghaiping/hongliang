package com.yoao.plugin.hl.controller.advertisement;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.MobileAuthMode;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.CodeListRequest;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.advertisement.AddAdvertisingInfoRequest;
import com.yoao.plugin.hl.dto.advertisement.GetAdvertisingInfoRequest;
import com.yoao.plugin.hl.dto.advertisement.MiniGetAdvertisingInfoReq;
import com.yoao.plugin.hl.dto.advertisement.UpdateAdvertisingInfoRequest;
import com.yoao.plugin.hl.service.advertisement.AdvertisingDomainService;
import com.yoao.plugin.hl.vo.advertisement.GetAdvertisingInfoDetailView;
import com.yoao.plugin.hl.vo.advertisement.GetAdvertisingInfoPageView;
import com.yoao.plugin.hl.vo.advertisement.MiniGetAdvertisingInfoView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/advertisings")
@AuthSystem
@Tag(name = "advertisings", description = "广告位")
public class AdvertisingController extends BaseController {

    @Autowired
    private AdvertisingDomainService advertisingDomainService;

    @GetMapping("/getAdvertisingInfoPage")
    @Operation(summary = "广告列表")
    public ApiResponse<PageResult<GetAdvertisingInfoPageView>> page(@Valid GetAdvertisingInfoRequest req) {
        return ApiResponse.ok(advertisingDomainService.page(req));
    }

    @PostMapping("/create")
    @Operation(summary = "新增广告位")
    public ApiResponse<String> create(@Valid @RequestBody AddAdvertisingInfoRequest req) {
        return ApiResponse.ok(advertisingDomainService.create(req, getCurrentAdminUserId()));
    }

    @PostMapping("/update")
    @Operation(summary = "修改广告位")
    public ApiResponse<Boolean> update(@Valid @RequestBody UpdateAdvertisingInfoRequest req) {
        return ApiResponse.ok(advertisingDomainService.update(req, getCurrentAdminUserId()));
    }

    @PostMapping("/publish")
    @Operation(summary = "发布广告位")
    public ApiResponse<Boolean> publish(@RequestBody @Valid CodeListRequest req) {
        return ApiResponse.ok(advertisingDomainService.publish(req, getCurrentAdminUserId()));
    }

    @PostMapping("/close")
    @Operation(summary = "关闭广告位")
    public ApiResponse<Boolean> close(@RequestBody @Valid CodeListRequest req) {
        return ApiResponse.ok(advertisingDomainService.close(req, getCurrentAdminUserId()));
    }

    @PostMapping("/delete")
    @Operation(summary = "删除广告位")
    public ApiResponse<Boolean> delete(@RequestBody @Valid CodeListRequest req) {
        return ApiResponse.ok(advertisingDomainService.delete(req, getCurrentAdminUserId()));
    }

    @PostMapping("/detail")
    @Operation(summary = "广告位置详情")
    public ApiResponse<GetAdvertisingInfoDetailView> detail(@RequestBody @Valid CodeRequest req) {
        return ApiResponse.ok(advertisingDomainService.detail(req));
    }

    @GetMapping("/miniDetail")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "获取广告位明细列表-小程序")
    public ApiResponse<MiniGetAdvertisingInfoView> miniDetail(@Valid MiniGetAdvertisingInfoReq req) {
        return ApiResponse.ok(advertisingDomainService.miniDetail(req));
    }
}
