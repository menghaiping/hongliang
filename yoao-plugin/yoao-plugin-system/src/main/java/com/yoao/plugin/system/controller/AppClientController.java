package com.yoao.plugin.system.controller;

import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.IdRequest;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.plugin.system.dto.AppClientGrantPermissionsRequest;
import com.yoao.plugin.system.dto.AppClientPageRequest;
import com.yoao.plugin.system.dto.AppClientSaveRequest;
import com.yoao.plugin.system.dto.StatusUpdateRequest;
import com.yoao.plugin.system.service.AppClientDomainService;
import com.yoao.plugin.system.service.MobilePermissionCatalogService;
import com.yoao.plugin.system.vo.AppClientCredentialView;
import com.yoao.plugin.system.vo.AppClientView;
import com.yoao.plugin.system.vo.MobilePermissionGroupView;
import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system/app-clients")
@AuthSystem
public class AppClientController {

    @Autowired
    private AppClientDomainService appClientDomainService;

    @Autowired
    private MobilePermissionCatalogService mobilePermissionCatalogService;

    @GetMapping
    @Operation(summary = "分页查询应用客户端")
    public ApiResponse<PageResult<AppClientView>> page(@Valid AppClientPageRequest request) {
        return ApiResponse.ok(appClientDomainService.page(
            request.getPageNum(), request.getPageSize(), request.getAppId(), request.getAppName(), request.getStatus()));
    }

    @GetMapping("/enabled")
    @Operation(summary = "查询启用的应用客户端")
    public ApiResponse<List<AppClientView>> enabled() {
        return ApiResponse.ok(appClientDomainService.listEnabled());
    }

    @GetMapping("/permission-catalog")
    @Operation(summary = "查询移动端权限目录")
    public ApiResponse<List<MobilePermissionGroupView>> permissionCatalog() {
        return ApiResponse.ok(mobilePermissionCatalogService.listCatalog());
    }

    @PostMapping("/detail")
    @Operation(summary = "查询应用客户端详情")
    public ApiResponse<AppClientView> detail(@Valid @RequestBody IdRequest request) {
        return ApiResponse.ok(appClientDomainService.getView(request.getId()));
    }

    @PostMapping("/credentials")
    @Operation(summary = "查询应用客户端凭证")
    public ApiResponse<AppClientCredentialView> credential(@Valid @RequestBody IdRequest request) {
        return ApiResponse.ok(appClientDomainService.getCredential(request.getId()));
    }

    @PostMapping
    @Operation(summary = "新增应用客户端")
    public ApiResponse<AppClientCredentialView> create(@Valid @RequestBody AppClientSaveRequest request) {
        return ApiResponse.ok(appClientDomainService.create(request));
    }

    @PutMapping
    @Operation(summary = "修改应用客户端")
    public ApiResponse<AppClientView> update(@Valid @RequestBody AppClientSaveRequest request) {
        return ApiResponse.ok(appClientDomainService.update(request.getId(), request));
    }

    @PutMapping("/status")
    @Operation(summary = "修改应用客户端状态")
    public ApiResponse<Void> updateStatus(@Valid @RequestBody StatusUpdateRequest request) {
        appClientDomainService.updateStatus(request.getId(), request.getStatus());
        return ApiResponse.ok("updated", null);
    }

    @PutMapping("/permissions")
    @Operation(summary = "应用客户端授权")
    public ApiResponse<Void> grantPermissions(@Valid @RequestBody AppClientGrantPermissionsRequest request) {
        appClientDomainService.grantPermissions(request.getId(), request.getPermissionCodes());
        return ApiResponse.ok("granted", null);
    }

    @PostMapping("/delete")
    @Operation(summary = "删除应用客户端")
    public ApiResponse<Void> delete(@Valid @RequestBody IdRequest request) {
        appClientDomainService.delete(request.getId());
        return ApiResponse.ok("deleted", null);
    }
}
