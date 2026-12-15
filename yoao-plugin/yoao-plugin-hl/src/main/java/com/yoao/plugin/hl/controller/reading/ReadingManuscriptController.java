package com.yoao.plugin.hl.controller.reading;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.MobileAuthMode;
import com.yoao.boot.common.*;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.reading.ReadingManuscriptPageRequest;
import com.yoao.plugin.hl.dto.reading.ReadingManuscriptSaveRequest;
import com.yoao.plugin.hl.dto.reading.ReadingManuscriptUpdateStatusRequest;
import com.yoao.plugin.hl.service.reading.ReadingManuscriptDomainService;
import com.yoao.plugin.hl.vo.reading.MiniReadingManuscriptDetailView;
import com.yoao.plugin.hl.vo.reading.ReadingManuscriptView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/readingManuscript")
@AuthSystem
@Tag(name = "readingManuscript", description = "朗读稿件")
public class ReadingManuscriptController extends BaseController {

    @Autowired
    private ReadingManuscriptDomainService readingmanuscriptDomainService;

    @GetMapping("/page")
    @Operation(summary = "朗读稿件分页")
    public ApiResponse<PageResult<ReadingManuscriptView>> page(@Valid ReadingManuscriptPageRequest request) {
        return ApiResponse.ok(readingmanuscriptDomainService.page(request));
    }

    @PostMapping("/detail")
    @Operation(summary = "朗读稿件详情")
    public ApiResponse<ReadingManuscriptView> detail(@Valid @RequestBody IdRequest request) {
        return ApiResponse.ok(readingmanuscriptDomainService.detail(request.getId()));
    }

    @PostMapping("/create")
    @Operation(summary = "新增朗读稿件")
    public ApiResponse<Boolean> create(@Valid @RequestBody ReadingManuscriptSaveRequest request) {
        return ApiResponse.ok(readingmanuscriptDomainService.create(request, getCurrentAdminUserId()));
    }

    @PutMapping("/update")
    @Operation(summary = "修改朗读稿件")
    public ApiResponse<Boolean> update(@Valid @RequestBody ReadingManuscriptSaveRequest request) {
        return ApiResponse.ok(readingmanuscriptDomainService.update(request, getCurrentAdminUserId()));
    }

    @PostMapping("/delete")
    @Operation(summary = "删除朗读稿件")
    public ApiResponse<Boolean> delete(@Valid @RequestBody IdListRequest request) {
        return ApiResponse.ok(readingmanuscriptDomainService.delete(request, getCurrentAdminUserId()));
    }

    @PostMapping("/updateStatus")
    @Operation(summary = "修改朗读稿件状态")
    public ApiResponse<Boolean> updateStatus(@Valid @RequestBody ReadingManuscriptUpdateStatusRequest request) {
        return ApiResponse.ok(readingmanuscriptDomainService.updateStatus(request, getCurrentAdminUserId()));
    }

    @GetMapping("/miniDetail")
    @Operation(summary = "朗读稿件详情-小程序")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    public ApiResponse<MiniReadingManuscriptDetailView> miniDetail(@Valid CodeRequest request) {
        return ApiResponse.ok(readingmanuscriptDomainService.miniDetail(request));
    }
}
