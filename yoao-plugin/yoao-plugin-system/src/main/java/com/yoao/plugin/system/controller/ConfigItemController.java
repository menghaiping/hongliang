package com.yoao.plugin.system.controller;

import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.IdRequest;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.plugin.system.dto.ConfigItemPageRequest;
import com.yoao.plugin.system.dto.ConfigItemSaveRequest;
import com.yoao.plugin.system.dto.StatusUpdateRequest;
import com.yoao.plugin.system.service.ConfigItemDomainService;
import com.yoao.plugin.system.vo.ConfigItemView;
import io.swagger.v3.oas.annotations.Operation;
import java.util.Map;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 配置项控制器。
 */
@RestController
@RequestMapping("/api/system/config-items")
@AuthSystem
public class ConfigItemController {

    @Autowired
    private ConfigItemDomainService configItemDomainService;

    /**
     * 分页查询数据。
     */
    @GetMapping
    @Operation(summary = "分页查询热刷新配置")
    public ApiResponse<PageResult<ConfigItemView>> page(@Valid ConfigItemPageRequest request) {
        return ApiResponse.ok(configItemDomainService.pageConfigs(
            request.getPageNum(), request.getPageSize(), request.getConfigKey(), request.getConfigName(), request.getStatus()));
    }

    /**
     * 获取支持热刷新的配置键。
     */
    @GetMapping("/supported-hot-refresh-keys")
    @Operation(summary = "查询支持热刷新的配置键")
    public ApiResponse<Map<String, String>> supportedHotRefreshKeys() {
        return ApiResponse.ok(configItemDomainService.supportedHotRefreshKeys());
    }

    /**
     * 获取详情数据。
     */
    @PostMapping("/detail")
    @Operation(summary = "查询配置详情")
    public ApiResponse<ConfigItemView> detail(@Valid @RequestBody IdRequest request) {
        return ApiResponse.ok(configItemDomainService.getView(request.getId()));
    }

    /**
     * 创建数据。
     */
    @PostMapping
    @Operation(summary = "新增热刷新配置")
    public ApiResponse<ConfigItemView> create(@Valid @RequestBody ConfigItemSaveRequest request) {
        return ApiResponse.ok(configItemDomainService.create(request));
    }

    /**
     * 更新数据。
     */
    @PutMapping
    @Operation(summary = "修改热刷新配置")
    public ApiResponse<ConfigItemView> update(@Valid @RequestBody ConfigItemSaveRequest request) {
        return ApiResponse.ok(configItemDomainService.update(request.getId(), request));
    }

    /**
     * 更新状态。
     */
    @PutMapping("/status")
    @Operation(summary = "修改热刷新配置状态")
    public ApiResponse<Void> updateStatus(@Valid @RequestBody StatusUpdateRequest request) {
        configItemDomainService.updateStatus(request.getId(), request.getStatus());
        return ApiResponse.ok("updated", null);
    }

    /**
     * 刷新配置。
     */
    @PutMapping("/refresh")
    @Operation(summary = "刷新单个配置")
    public ApiResponse<Void> refresh(@Valid @RequestBody IdRequest request) {
        configItemDomainService.refresh(request.getId());
        return ApiResponse.ok("refreshed", null);
    }

    /**
     * 删除数据。
     */
    @PostMapping("/delete")
    @Operation(summary = "删除热刷新配置")
    public ApiResponse<Void> delete(@Valid @RequestBody IdRequest request) {
        configItemDomainService.delete(request.getId());
        return ApiResponse.ok("deleted", null);
    }
}
