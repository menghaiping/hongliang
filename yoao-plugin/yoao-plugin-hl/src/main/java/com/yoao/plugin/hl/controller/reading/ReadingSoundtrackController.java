package com.yoao.plugin.hl.controller.reading;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.MobileAuthMode;
import com.yoao.boot.common.*;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.reading.ReadingSoundtrackPageRequest;
import com.yoao.plugin.hl.dto.reading.ReadingSoundtrackSaveRequest;
import com.yoao.plugin.hl.dto.reading.ReadingSoundtrackUpdateStatusRequest;
import com.yoao.plugin.hl.service.reading.ReadingSoundtrackDomainService;
import com.yoao.plugin.hl.vo.reading.MiniReadingSoundtrackView;
import com.yoao.plugin.hl.vo.reading.ReadingSoundtrackView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/readingSoundtrack")
@AuthSystem
@Tag(name = "readingSoundtrack", description = "朗读配乐")
public class ReadingSoundtrackController extends BaseController {

    @Autowired
    private ReadingSoundtrackDomainService readingsoundtrackDomainService;

    @GetMapping("/page")
    @Operation(summary = "朗读配乐分页")
    public ApiResponse<PageResult<ReadingSoundtrackView>> page(@Valid ReadingSoundtrackPageRequest request) {
        return ApiResponse.ok(readingsoundtrackDomainService.page(request));
    }

    @PostMapping("/detail")
    @Operation(summary = "朗读配乐详情")
    public ApiResponse<ReadingSoundtrackView> detail(@Valid @RequestBody IdRequest request) {
        return ApiResponse.ok(readingsoundtrackDomainService.detail(request));
    }

    @PostMapping("/create")
    @Operation(summary = "新增朗读配乐")
    public ApiResponse<Boolean> create(@Valid @RequestBody ReadingSoundtrackSaveRequest request) {
        return ApiResponse.ok(readingsoundtrackDomainService.create(request, getCurrentAdminUserId()));
    }

    @PutMapping
    @Operation(summary = "修改朗读配乐")
    public ApiResponse<Boolean> update(@Valid @RequestBody ReadingSoundtrackSaveRequest request) {
        return ApiResponse.ok(readingsoundtrackDomainService.update(request, getCurrentAdminUserId()));
    }

    @PostMapping("/delete")
    @Operation(summary = "删除朗读配乐")
    public ApiResponse<Boolean> delete(@Valid @RequestBody IdListRequest request) {
        return ApiResponse.ok(readingsoundtrackDomainService.delete(request, getCurrentAdminUserId()));
    }

    @GetMapping("/miniPage")
    @Operation(summary = "朗读配乐分页-小程序")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    public ApiResponse<List<MiniReadingSoundtrackView>> miniPage(@Valid PageRequest request) {
        return ApiResponse.ok(readingsoundtrackDomainService.miniPage(request));
    }

    @PostMapping("/updateStatus")
    @Operation(summary = "修改朗读配乐状态")
    public ApiResponse<Boolean> updateStatus(@Valid @RequestBody ReadingSoundtrackUpdateStatusRequest request) {
        return ApiResponse.ok(readingsoundtrackDomainService.updateStatus(request, getCurrentAdminUserId()));
    }
}
