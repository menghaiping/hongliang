package com.yoao.plugin.system.controller;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.IdRequest;
import com.yoao.boot.common.PageResult;
import com.yoao.plugin.system.dto.DataRoleSaveRequest;
import com.yoao.plugin.system.service.DataPermissionCatalogService;
import com.yoao.plugin.system.service.DataRoleDomainService;
import com.yoao.plugin.system.vo.DataPermissionMethodView;
import com.yoao.plugin.system.vo.DataRoleView;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/system/data-roles")
@AuthSystem
public class DataRoleController {
    @Autowired private DataRoleDomainService service;
    @Autowired private DataPermissionCatalogService catalogService;

    @GetMapping
    public ApiResponse<PageResult<DataRoleView>> page(@Valid com.yoao.plugin.system.dto.RolePageRequest request) {
        return ApiResponse.ok(service.page(request.getPageNum(), request.getPageSize(), request.getName(), request.getStatus()));
    }
    @GetMapping("/options")
    public ApiResponse<List<com.yoao.plugin.system.entity.SystemDataRole>> options() { return ApiResponse.ok(service.listEnabled()); }
    @GetMapping("/catalog")
    public ApiResponse<List<DataPermissionMethodView>> catalog() { return ApiResponse.ok(catalogService.listMethods()); }
    @PostMapping("/detail")
    public ApiResponse<DataRoleView> detail(@Valid @RequestBody IdRequest request) { return ApiResponse.ok(service.getView(request.getId())); }
    @PostMapping
    public ApiResponse<DataRoleView> create(@Valid @RequestBody DataRoleSaveRequest request) { return ApiResponse.ok(service.create(request)); }
    @PutMapping
    public ApiResponse<DataRoleView> update(@Valid @RequestBody DataRoleSaveRequest request) { return ApiResponse.ok(service.update(request.getId(), request)); }
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@Valid @RequestBody IdRequest request) { service.delete(request.getId()); return ApiResponse.ok("deleted", null); }
}
