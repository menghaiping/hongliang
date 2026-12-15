package com.yoao.plugin.hl.controller.reading;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.MobileAuthMode;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.CodeListRequest;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.reading.*;
import com.yoao.plugin.hl.service.reading.ReadingDailyDomainService;
import com.yoao.plugin.hl.vo.reading.MiniReadingDailyManuscriptView;
import com.yoao.plugin.hl.vo.reading.ReadingDailyView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/readingDaily")
@AuthSystem
@Tag(name = "readingDaily", description = "朗读每日一读")
public class ReadingDailyController extends BaseController {

    @Autowired
    private ReadingDailyDomainService readingdailyDomainService;

    @GetMapping("/page")
    @Operation(summary = "朗读每日一读分页")
    public ApiResponse<PageResult<ReadingDailyView>> page(@Valid ReadingDailyPageRequest request) {
        return ApiResponse.ok(readingdailyDomainService.page(request));
    }

    @PostMapping("/detail")
    @Operation(summary = "朗读每日一读详情")
    public ApiResponse<ReadingDailyView> detail(@Valid @RequestBody ReadingDailyKeyRequest request) {
        return ApiResponse.ok(readingdailyDomainService.detail(request));
    }

    @PostMapping("/create")
    @Operation(summary = "创建每日一读")
    public ApiResponse<Boolean> create(@Valid @RequestBody ReadingDailySaveRequest request) {
        return ApiResponse.ok(readingdailyDomainService.create(request, getCurrentAdminUserId()));
    }

    @PutMapping
    @Operation(summary = "更新每日一读")
    public ApiResponse<Boolean> update(@Valid @RequestBody ReadingDailySaveRequest request) {
        return ApiResponse.ok(readingdailyDomainService.update(request, getCurrentAdminUserId()));
    }

    @PostMapping("/delete")
    @Operation(summary = "删除每日一读")
    public ApiResponse<Boolean> delete(@Valid @RequestBody CodeListRequest request) {
        return ApiResponse.ok(readingdailyDomainService.delete(request, getCurrentAdminUserId()));
    }

    @PostMapping("/updateStatus")
    @Operation(summary = "更新每日一读状态")
    public ApiResponse<Boolean> updateStatus(@Valid @RequestBody ReadingDailyUpdateStatusRequest request) {
        return ApiResponse.ok(readingdailyDomainService.updateStatus(request, getCurrentAdminUserId()));
    }

    @GetMapping("/miniGetDailyManuscriptPage")
    @Operation(summary = "获取每日一读稿件分页-小程序")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    public ApiResponse<List<MiniReadingDailyManuscriptView>> miniGetDailyManuscriptPage(@Valid MiniDailyManuscriptPageRequest request) {
        return ApiResponse.ok(readingdailyDomainService.miniGetDailyManuscriptPage(request));
    }
}
