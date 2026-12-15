package com.yoao.plugin.system.controller;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.IdRequest;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.excel.util.ExcelUtil;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.system.dto.ChangePasswordRequest;
import com.yoao.plugin.system.dto.ProfileUpdateRequest;
import com.yoao.plugin.system.dto.ResetPasswordRequest;
import com.yoao.plugin.system.dto.StatusUpdateRequest;
import com.yoao.plugin.system.dto.UserPageRequest;
import com.yoao.plugin.system.dto.UserSaveRequest;
import com.yoao.plugin.system.service.UserDomainService;
import com.yoao.plugin.system.vo.FileUploadView;
import com.yoao.plugin.system.vo.UserExportView;
import com.yoao.plugin.system.vo.UserView;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/system/users")
@AuthSystem
public class UserController extends BaseController {

    @Autowired
    private UserDomainService userDomainService;

    @GetMapping
    @Operation(summary = "分页查询用户")
    public ApiResponse<PageResult<UserView>> page(@Valid UserPageRequest request) {
        return ApiResponse.ok(userDomainService.pageUsers(request));
    }

    @PostMapping("/detail")
    @Operation(summary = "查询用户详情")
    public ApiResponse<UserView> detail(@Valid @RequestBody IdRequest request) {
        return ApiResponse.ok(userDomainService.getView(request.getId()));
    }

    @PostMapping
    @Operation(summary = "新增用户")
    public ApiResponse<UserView> create(@Valid @RequestBody UserSaveRequest request) {
        return ApiResponse.ok(userDomainService.create(request));
    }

    @PutMapping
    @Operation(summary = "修改用户")
    public ApiResponse<UserView> update(@Valid @RequestBody UserSaveRequest request) {
        return ApiResponse.ok(userDomainService.update(request.getId(), request));
    }

    @PutMapping("/status")
    @Operation(summary = "修改用户状态")
    public ApiResponse<Void> updateStatus(@Valid @RequestBody StatusUpdateRequest request) {
        userDomainService.updateStatus(request.getId(), request.getStatus());
        return ApiResponse.ok("updated", null);
    }

    @PutMapping("/reset-password")
    @Operation(summary = "重置用户密码")
    public ApiResponse<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        userDomainService.resetPassword(request.getId(), request.getNewPassword());
        return ApiResponse.ok("reset", null);
    }

    @PostMapping("/delete")
    @Operation(summary = "删除用户")
    public ApiResponse<Void> delete(@Valid @RequestBody IdRequest request) {
        userDomainService.delete(request.getId());
        return ApiResponse.ok("deleted", null);
    }

    @GetMapping("/profile/me")
    @Operation(summary = "获取当前个人信息")
    public ApiResponse<UserView> profile() {
        return ApiResponse.ok(userDomainService.getView(getCurrentAdminUserId()));
    }

    @PutMapping("/profile/me")
    @Operation(summary = "修改当前个人信息")
    public ApiResponse<UserView> updateProfile(@Valid @RequestBody ProfileUpdateRequest request) {
        return ApiResponse.ok(userDomainService.updateProfile(request));
    }

    @PostMapping("/profile/me/avatar/upload")
    @Operation(summary = "上传当前头像")
    public ApiResponse<FileUploadView> uploadProfileAvatar(@RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(userDomainService.uploadAvatar(file));
    }

    @PutMapping("/profile/me/password")
    @Operation(summary = "修改当前密码")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userDomainService.changePassword(request);
        return ApiResponse.ok("changed", null);
    }

    @PostMapping("/avatar/upload")
    @Operation(summary = "上传用户头像")
    public ApiResponse<FileUploadView> uploadAvatar(@RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(userDomainService.uploadAvatar(file));
    }

    @PostMapping("/export")
    @Operation(summary = "导出用户列表")
    public void export(@RequestBody UserPageRequest request, HttpServletResponse response) throws Exception {
        ExcelUtil.exportFun(response, "用户信息", UserExportView.class, userDomainService.exportUserList(request));
    }

}
