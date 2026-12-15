package com.yoao.plugin.hl.controller.lecturer;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.MobileAuthMode;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.common.PageRequest;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.lecturer.AddLecturerReq;
import com.yoao.plugin.hl.dto.lecturer.EditLecturerReq;
import com.yoao.plugin.hl.dto.lecturer.FreezeLecturerReq;
import com.yoao.plugin.hl.dto.lecturer.GetLecturerPageReq;
import com.yoao.plugin.hl.service.lecturer.LecturerServiceImpl;
import com.yoao.plugin.hl.vo.lecturer.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * <p>
 * 讲师基础信息 前端控制器
 * </p>
 *
 * @author yqp
 * @since 2021-07-13
 */
@RestController
@RequestMapping("/api/lecturer")
@Tag(name = "LECTURER - 讲师管理")
@AuthSystem
public class LecturerController extends BaseController {

    @Autowired
    private LecturerServiceImpl lecturerService;

    @Operation(summary = "新增讲师", description = "保存讲师信息")
    @PostMapping(value = "/addLecturer")
    public ApiResponse<Boolean> addLecturer(@RequestBody @Valid AddLecturerReq req) {
        req.setUserId(getCurrentAdminUserId());
        return ApiResponse.ok(lecturerService.addLecturer(req));
    }

    @Operation(summary = "查询讲师列表", description = "分页查询讲师信息")
    @GetMapping(value = "/getLecturerPage")
    public ApiResponse<IPage<GetLecturerPageResp>> getLecturerPage(GetLecturerPageReq req) {
        return ApiResponse.ok(lecturerService.getLecturerPage(req));
    }

    @Operation(summary = "讲师编辑详情", description = "查询讲师详细信息")
    @GetMapping(value = "/getLecturerDetails")
    public ApiResponse<EditLecturerDetailsResp> getLecturerDetails(CodeRequest req) {
        return ApiResponse.ok(lecturerService.getLecturerDetails(req.getCode()));
    }

    @Operation(summary = "编辑讲师", description = "更新讲师信息")
    @PutMapping(value = "/updateLecturer")
    public ApiResponse<Boolean> updateLecturer(@RequestBody @Valid EditLecturerReq req) {
        req.setUserId(getCurrentAdminUserId());
        return ApiResponse.ok(lecturerService.updateLecturer(req));
    }

    @Operation(summary = "讲师详情", description = "全部信息")
    @GetMapping(value = "/getLecturerInfo")
    public ApiResponse<GetLecturerInfoResp> getLecturerInfo(CodeRequest req) {
        return ApiResponse.ok(lecturerService.getLecturerInfo(req.getCode()));
    }

    @Operation(summary = "讲师详情-头部信息", description = "查询讲师头部基本信息")
    @GetMapping(value = "/getHeadLecturer")
    public ApiResponse<GetHeadLecturerResp> getHeadLecturer(CodeRequest req) {
        return ApiResponse.ok(lecturerService.getHeadLecturer(req.getCode()));
    }

    @Operation(summary = "讲师详情", description = "查询讲师详细信息")
    @GetMapping(value = "/getBasicLecturer")
    public ApiResponse<GetBasicLecturerResp> getBasicLecturer(CodeRequest req) {
        return ApiResponse.ok(lecturerService.getBasicLecturer(req.getCode()));
    }

    @Operation(summary = "冻结/解冻讲师", description = "冻结或解冻讲师状态")
    @PutMapping(value = "/freezeLecturer")
    public ApiResponse<Boolean> freezeLecturer(@RequestBody @Valid FreezeLecturerReq req) {
        req.setUserId(getCurrentAdminUserId());
        return ApiResponse.ok(lecturerService.freezeLecturer(req));
    }

    @Operation(summary = "mini-教师风采", description = "读取讲师管理的头像展示")
    @GetMapping(value = "/getLecturerStyle")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    public ApiResponse<IPage<LecturerStyleResp>> getLecturerStyle(PageRequest req) {
        return ApiResponse.ok(lecturerService.getLecturerStyle(req));
    }

}
