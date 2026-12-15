package com.yoao.plugin.hl.controller.reading;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.MobileAuthMode;
import com.yoao.boot.common.*;
import com.yoao.boot.excel.util.ExcelUtil;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.reading.*;
import com.yoao.plugin.hl.service.reading.ReadingDomainService;
import com.yoao.plugin.hl.vo.reading.MiniMyReadingView;
import com.yoao.plugin.hl.vo.reading.MiniReadingView;
import com.yoao.plugin.hl.vo.reading.ReadingDetailView;
import com.yoao.plugin.hl.vo.reading.ReadingStatisticsView;
import com.yoao.plugin.hl.vo.reading.ReadingView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/reading")
@AuthSystem
@Tag(name = "reading", description = "朗读音频")
public class ReadingController extends BaseController {

    @Autowired
    private ReadingDomainService readingDomainService;

    @GetMapping("/page")
    @Operation(summary = "朗读音频分页")
    public ApiResponse<PageResult<ReadingView>> page(@Valid ReadingPageRequest request) {
        return ApiResponse.ok(readingDomainService.page(request));
    }

    @PostMapping("/miniCreate")
    @Operation(summary = "朗读音频创建-小程序")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    public ApiResponse<Boolean> miniCreate(@Valid @RequestBody ReadingSaveRequest request) {
        return ApiResponse.ok(readingDomainService.miniCreate(request, getCurrentCustomerCode(), getCurrentMobileUserId()));
    }

    @PutMapping("/updateIsShow")
    @Operation(summary = "朗读音频更新是否显示")
    public ApiResponse<Boolean> updateIsShow(@Valid @RequestBody ReadingUpdateIsShowRequest request) {
        return ApiResponse.ok(readingDomainService.updateIsShow(request, getCurrentAdminUserId()));
    }

    @PostMapping("/delete")
    @Operation(summary = "朗读音频删除")
    public ApiResponse<Boolean> delete(@Valid @RequestBody CodeListRequest request) {
        return ApiResponse.ok(readingDomainService.delete(request, getCurrentAdminUserId()));
    }

    @GetMapping("/miniPage")
    @Operation(summary = "朗读音频分页-小程序")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    public ApiResponse<List<MiniReadingView>> miniPage(@Valid PageRequest request) {
        return ApiResponse.ok(readingDomainService.miniPage(request));
    }

    @PostMapping("/miniAddViewNum")
    @Operation(summary = "朗读音频增加浏览次数")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    public ApiResponse<Boolean> miniAddViewNum(@Valid @RequestBody CodeRequest request) {
        return ApiResponse.ok(readingDomainService.miniAddViewNum(request));
    }

    @PutMapping("/review")
    @Operation(summary = "朗读音频审核")
    public ApiResponse<Boolean> review(@Valid @RequestBody ReadingReviewRequest request) {
        return ApiResponse.ok(readingDomainService.review(request, getCurrentAdminUserId()));
    }

    @PostMapping("/reparse")
    @Operation(summary = "重新解析朗读音频")
    @AuthSystem(sign = false, login = false)
    public ApiResponse<Boolean> reparse(@Valid @RequestBody CodeRequest request) {
        return ApiResponse.ok(readingDomainService.reparse(request.getCode(), getCurrentAdminUserId()));
    }

    @GetMapping("/miniMyReading")
    @Operation(summary = "我的朗读音频-小程序")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    public ApiResponse<PageResult<MiniMyReadingView>> miniMyReading(@Valid MiniMyReadingRequest request) {
        request.setCustomerCode(getCurrentCustomerCode());
        return ApiResponse.ok(readingDomainService.miniMyReading(request));
    }

    @PostMapping("/miniDelete")
    @Operation(summary = "我的朗读音频删除-小程序")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    public ApiResponse<Boolean> miniDelete(@Valid @RequestBody CodeRequest request) {
        return ApiResponse.ok(readingDomainService.miniDelete(request, getCurrentCustomerCode(), getCurrentMobileUserId()));
    }

    @PostMapping("/readingStatistics")
    @Operation(summary = "朗读音频统计")
    public ApiResponse<List<ReadingStatisticsView>> readingStatistics() {
        return ApiResponse.ok(readingDomainService.readingStatistics());
    }

    @GetMapping("/readingDetailPage")
    @Operation(summary = "朗读明细分页查询")
    public ApiResponse<PageResult<ReadingDetailView>> readingDetailPage(@Valid ReadingDetailPageRequest request) {
        return ApiResponse.ok(readingDomainService.readingDetailPage(request));
    }

    @PostMapping("/readingDetailExport")
    @Operation(summary = "朗读明细导出")
    public void readingDetailExport(@RequestBody ReadingDetailPageRequest request, HttpServletResponse response) throws Exception {
        ExcelUtil.exportFun(response, "朗读明细", ReadingDetailView.class, readingDomainService.readingDetailList(request));
    }
}
