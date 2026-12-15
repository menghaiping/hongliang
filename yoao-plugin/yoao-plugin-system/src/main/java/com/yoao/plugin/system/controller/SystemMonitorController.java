package com.yoao.plugin.system.controller;

import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.plugin.system.service.SystemMonitorService;
import com.yoao.plugin.system.vo.SystemMonitorView;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * systemmonitor控制器。
 */
@RestController
@RequestMapping("/api/system/monitor")
@AuthSystem
public class SystemMonitorController {

    private final SystemMonitorService systemMonitorService;

    public SystemMonitorController(SystemMonitorService systemMonitorService) {
        this.systemMonitorService = systemMonitorService;
    }

    /**
     * 获取概览数据。
     */
    @GetMapping("/overview")
    @Operation(summary = "获取系统监控概览")
    public ApiResponse<SystemMonitorView> overview() {
        return ApiResponse.ok(systemMonitorService.overview());
    }
}
