package com.yoao.plugin.system.controller;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.IdRequest;
import com.yoao.boot.common.PageResult;
import com.yoao.plugin.system.dto.RoleGrantMenusRequest;
import com.yoao.plugin.system.dto.RolePageRequest;
import com.yoao.plugin.system.dto.RoleSaveRequest;
import com.yoao.plugin.system.dto.StatusUpdateRequest;
import com.yoao.plugin.system.entity.SystemRole;
import com.yoao.plugin.system.service.RoleDomainService;
import com.yoao.plugin.system.vo.RoleView;
import com.yoao.plugin.system.vo.UserView;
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
@RequestMapping("/api/system/roles")
@AuthSystem
public class RoleController {

    @Autowired
    private RoleDomainService roleDomainService;

    @GetMapping
    @Operation(summary = "分页查询角色")
    public ApiResponse<PageResult<RoleView>> page(@Valid RolePageRequest request) {
        return ApiResponse.ok(roleDomainService.pageRoles(
            request.getPageNum(),
            request.getPageSize(),
            request.getName(),
            request.getStatus()
        ));
    }

    @GetMapping("/options")
    @Operation(summary = "查询启用的角色")
    public ApiResponse<List<SystemRole>> options() {
        return ApiResponse.ok(roleDomainService.listEnabledRoles());
    }

    @PostMapping("/detail")
    @Operation(summary = "查询角色详情")
    public ApiResponse<RoleView> detail(@Valid @RequestBody IdRequest request) {
        return ApiResponse.ok(roleDomainService.getView(request.getId()));
    }

    @PostMapping("/users")
    @Operation(summary = "查询角色用户")
    public ApiResponse<List<UserView>> users(@Valid @RequestBody IdRequest request) {
        return ApiResponse.ok(roleDomainService.listUsers(request.getId()));
    }

    @PostMapping
    @Operation(summary = "新增角色")
    public ApiResponse<RoleView> create(@Valid @RequestBody RoleSaveRequest request) {
        return ApiResponse.ok(roleDomainService.create(request));
    }

    @PutMapping
    @Operation(summary = "修改角色")
    public ApiResponse<RoleView> update(@Valid @RequestBody RoleSaveRequest request) {
        return ApiResponse.ok(roleDomainService.update(request.getId(), request));
    }

    @PutMapping("/status")
    @Operation(summary = "修改角色状态")
    public ApiResponse<Void> updateStatus(@Valid @RequestBody StatusUpdateRequest request) {
        roleDomainService.updateStatus(request.getId(), request.getStatus());
        return ApiResponse.ok("updated", null);
    }

    @PutMapping("/menus")
    @Operation(summary = "授权角色菜单")
    public ApiResponse<Void> grantMenus(@Valid @RequestBody RoleGrantMenusRequest request) {
        roleDomainService.grantMenus(request.getId(), request.getMenuIds());
        return ApiResponse.ok("granted", null);
    }

    @PostMapping("/delete")
    @Operation(summary = "删除角色")
    public ApiResponse<Void> delete(@Valid @RequestBody IdRequest request) {
        roleDomainService.delete(request.getId());
        return ApiResponse.ok("deleted", null);
    }
}