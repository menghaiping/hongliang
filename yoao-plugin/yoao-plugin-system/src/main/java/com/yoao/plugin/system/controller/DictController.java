package com.yoao.plugin.system.controller;

import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.common.*;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.plugin.system.dto.DictChildrenBatchQueryRequest;
import com.yoao.plugin.system.dto.DictChildrenQueryRequest;
import com.yoao.plugin.system.dto.DictPageRequest;
import com.yoao.plugin.system.dto.DictSaveRequest;
import com.yoao.plugin.system.dto.DictSelectRequest;
import com.yoao.plugin.system.dto.DictTreeListRequest;
import com.yoao.plugin.system.dto.StatusUpdateRequest;
import com.yoao.plugin.system.service.DictDomainService;
import com.yoao.plugin.system.vo.DictOptionView;
import com.yoao.plugin.system.vo.DictView;
import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import java.util.Map;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system/dicts")
@AuthSystem
public class DictController {

    @Autowired
    private DictDomainService dictDomainService;

    @GetMapping
    @Operation(summary = "分页查询字典")
    public ApiResponse<PageResult<DictView>> page(@Valid DictPageRequest request) {
        return ApiResponse.ok(dictDomainService.page(
            request.getPageNum(),
            request.getPageSize(),
            request.getCode(),
            request.getName(),
            request.getStatus()
        ));
    }

    @GetMapping("/tree-list")
    @Operation(summary = "查询字典树列表")
    public ApiResponse<List<DictView>> treeList(@Valid DictTreeListRequest request) {
        return ApiResponse.ok(dictDomainService.listTrees(request.getStatus()));
    }

    @PostMapping("/detail")
    @Operation(summary = "查询字典详情")
    public ApiResponse<DictView> detail(@Valid @RequestBody IdRequest request) {
        return ApiResponse.ok(dictDomainService.getTree(request.getId()));
    }

    @PostMapping("/children")
    @Operation(summary = "查询字典子节点")
    public ApiResponse<List<DictView>> children(@Valid @RequestBody DictChildrenQueryRequest request) {
        return ApiResponse.ok(dictDomainService.listChildren(request.getCode(), request.getStatus()));
    }

    @GetMapping("/childrenByCodes")
    @Operation(summary = "批量查询字典子节点")
    public ApiResponse<Map<String, List<DictView>>> childrenByCodes(@Valid DictChildrenQueryRequest request) {
        return ApiResponse.ok(dictDomainService.listChildrenByCodes(List.of(request.getCode()
                .split(",")), request.getStatus()));
    }

    @PostMapping("/tree")
    @Operation(summary = "按编码查询字典树")
    public ApiResponse<DictView> tree(@Valid @RequestBody CodeRequest request) {
        return ApiResponse.ok(dictDomainService.getTreeByCode(request.getCode()));
    }

    @PostMapping
    @Operation(summary = "新增字典")
    public ApiResponse<DictView> create(@Valid @RequestBody DictSaveRequest request) {
        return ApiResponse.ok(dictDomainService.create(request));
    }

    @PutMapping
    @Operation(summary = "修改字典")
    public ApiResponse<DictView> update(@Valid @RequestBody DictSaveRequest request) {
        return ApiResponse.ok(dictDomainService.update(request.getId(), request));
    }

    @PutMapping("/status")
    @Operation(summary = "修改字典状态")
    public ApiResponse<Void> updateStatus(@Valid @RequestBody StatusUpdateRequest request) {
        dictDomainService.updateStatus(request.getId(), request.getStatus());
        return ApiResponse.ok("updated", null);
    }

    @PostMapping("/delete")
    @Operation(summary = "删除字典")
    public ApiResponse<Void> delete(@Valid @RequestBody IdRequest request) {
        dictDomainService.delete(request.getId());
        return ApiResponse.ok("deleted", null);
    }

    @PutMapping("/cache/refresh")
    @Operation(summary = "刷新字典缓存")
    public ApiResponse<Void> refreshCache(@Valid @RequestBody CodeRequest request) {
        dictDomainService.refreshCache(request.getCode());
        return ApiResponse.ok("refreshed", null);
    }

    @PostMapping("/detailView")
    @Operation(summary = "查询字典详情-移动端")
    @AuthSystem(login = false, sign = false)
    public ApiResponse<DictView> detailView(@Valid @RequestBody IdRequest request) {
        return ApiResponse.ok(dictDomainService.getTree(request.getId()));
    }

    @PostMapping("/detailByCode")
    @Operation(summary = "查询字典详情（编码）-移动端")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE}, login = false, sign = false)
    public ApiResponse<DictView> detailByCode(@Valid @RequestBody CodeRequest request) {
        return ApiResponse.ok(dictDomainService.getTreeByCode(request.getCode()));
    }

    @PostMapping("/detailByCodes")
    @Operation(summary = "批量查询字典详情（编码）-移动端")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE}, login = false, sign = false)
    public ApiResponse<List<DictView>> detailByCodes(@Valid @RequestBody CodeListRequest request) {
        return ApiResponse.ok(dictDomainService.getTreeByCodes(request.getCodes()));
    }

    @GetMapping("/selectDictEntity")
    @Operation(summary = "字典数据下拉框", description = "code 英文逗号分割，返回 code -> (子项code -> 下拉项)，父级默认值挂在 defaultValue 下")
    public ApiResponse<Map<String, Map<String, DictOptionView>>> selectDictEntity(@Valid DictSelectRequest request) {
        return ApiResponse.ok(dictDomainService.selectDictEntity(request.getCode(), request.getStatus()));
    }

    @GetMapping("/selectDictEntityNoCache")
    @Operation(summary = "字典数据下拉框-无缓存", description = "code 英文逗号分割，返回 code -> (子项code -> 下拉项)，父级默认值挂在 defaultValue 下")
    public ApiResponse<Map<String, Map<String, DictOptionView>>> selectDictEntityNoCache(@Valid DictSelectRequest request) {
        return ApiResponse.ok(dictDomainService.selectDictEntityNoCache(request.getCode(), request.getStatus()));
    }

}
