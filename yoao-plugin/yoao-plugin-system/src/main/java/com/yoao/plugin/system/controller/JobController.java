package com.yoao.plugin.system.controller;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.IdRequest;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.scheduler.handler.JobParameterSchema;
import com.yoao.plugin.system.dto.JobCronUpdateRequest;
import com.yoao.plugin.system.dto.JobPageRequest;
import com.yoao.plugin.system.dto.JobSaveRequest;
import com.yoao.plugin.system.dto.StatusUpdateRequest;
import com.yoao.plugin.system.service.JobDomainService;
import com.yoao.plugin.system.vo.JobView;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;

/**
 * 定时任务管理接口。
 */
@RestController
@RequestMapping("/api/system/jobs")
@AuthSystem
public class JobController {

    @Autowired
    private JobDomainService jobDomainService;

    @GetMapping
    @Operation(summary = "分页查询定时任务")
    public ApiResponse<PageResult<JobView>> page(@Valid JobPageRequest request) {
        return ApiResponse.ok(jobDomainService.pageJobs(
            request.getPageNum(), request.getPageSize(), request.getJobKey(), request.getJobName(), request.getStatus()));
    }

    @GetMapping("/handlers")
    @Operation(summary = "查询已注册任务处理器")
    public ApiResponse<Map<String, String>> handlers() {
        return ApiResponse.ok(jobDomainService.supportedHandlers());
    }

    @GetMapping("/handlers/schemas")
    @Operation(summary = "查询任务处理器参数表单定义")
    public ApiResponse<Map<String, JobParameterSchema>> handlerSchemas() {
        return ApiResponse.ok(jobDomainService.supportedHandlerSchemas());
    }

    @PostMapping("/detail")
    @Operation(summary = "查询定时任务详情")
    public ApiResponse<JobView> detail(@Valid @RequestBody IdRequest request) {
        return ApiResponse.ok(jobDomainService.getView(request.getId()));
    }

    @PostMapping
    @Operation(summary = "新增定时任务")
    public ApiResponse<JobView> create(@Valid @RequestBody JobSaveRequest request) {
        return ApiResponse.ok(jobDomainService.create(request));
    }

    @PutMapping
    @Operation(summary = "修改定时任务")
    public ApiResponse<JobView> update(@Valid @RequestBody JobSaveRequest request) {
        return ApiResponse.ok(jobDomainService.update(request.getId(), request));
    }

    @PutMapping("/cron")
    @Operation(summary = "动态修改定时任务 cron")
    public ApiResponse<JobView> updateCron(@Valid @RequestBody JobCronUpdateRequest request) {
        return ApiResponse.ok(jobDomainService.updateCron(request.getId(), request.getCronExpression()));
    }

    @PutMapping("/status")
    @Operation(summary = "修改定时任务状态")
    public ApiResponse<Void> updateStatus(@Valid @RequestBody StatusUpdateRequest request) {
        jobDomainService.updateStatus(request.getId(), request.getStatus());
        return ApiResponse.ok("已更新", null);
    }

    @PostMapping("/run-once")
    @Operation(summary = "立即执行一次定时任务")
    public ApiResponse<Void> runOnce(@Valid @RequestBody IdRequest request) {
        jobDomainService.runOnce(request.getId());
        return ApiResponse.ok("已执行", null);
    }

    @PostMapping("/delete")
    @Operation(summary = "删除定时任务")
    public ApiResponse<Void> delete(@Valid @RequestBody IdRequest request) {
        jobDomainService.delete(request.getId());
        return ApiResponse.ok("已删除", null);
    }
}