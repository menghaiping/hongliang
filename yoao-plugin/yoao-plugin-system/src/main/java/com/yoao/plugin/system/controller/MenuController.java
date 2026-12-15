package com.yoao.plugin.system.controller;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.IdRequest;
import com.yoao.boot.common.PageResult;
import com.yoao.plugin.system.dto.MenuPageRequest;
import com.yoao.plugin.system.dto.MenuSaveRequest;
import com.yoao.plugin.system.dto.MenuTreeQueryRequest;
import com.yoao.plugin.system.dto.StatusUpdateRequest;
import com.yoao.plugin.system.service.MenuDomainService;
import com.yoao.plugin.system.vo.MenuTreeNode;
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
@RequestMapping("/api/system/menus")
@AuthSystem
public class MenuController {

    @Autowired
    private MenuDomainService menuDomainService;

    @GetMapping
    @Operation(summary = "分页查询菜单")
    public ApiResponse<PageResult<MenuTreeNode>> page(@Valid MenuPageRequest request) {
        return ApiResponse.ok(menuDomainService.pageMenus(
            request.getPageNum(),
            request.getPageSize(),
            request.getStatus(),
            request.getName()
        ));
    }

    @GetMapping("/tree")
    @Operation(summary = "查询菜单树")
    public ApiResponse<List<MenuTreeNode>> tree(@Valid MenuTreeQueryRequest request) {
        return ApiResponse.ok(menuDomainService.listTree(request.getStatus(), request.getName()));
    }

    @PostMapping
    @Operation(summary = "新增菜单")
    public ApiResponse<Object> create(@Valid @RequestBody MenuSaveRequest request) {
        return ApiResponse.ok(menuDomainService.create(request));
    }

    @PutMapping
    @Operation(summary = "修改菜单")
    public ApiResponse<Object> update(@Valid @RequestBody MenuSaveRequest request) {
        return ApiResponse.ok(menuDomainService.update(request.getId(), request));
    }

    @PutMapping("/status")
    @Operation(summary = "修改菜单状态")
    public ApiResponse<Void> updateStatus(@Valid @RequestBody StatusUpdateRequest request) {
        menuDomainService.updateStatus(request.getId(), request.getStatus());
        return ApiResponse.ok("updated", null);
    }

    @PostMapping("/delete")
    @Operation(summary = "删除菜单")
    public ApiResponse<Void> delete(@Valid @RequestBody IdRequest request) {
        menuDomainService.delete(request.getId());
        return ApiResponse.ok("deleted", null);
    }
}