package com.yoao.plugin.system.controller;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.common.ApiResponse;
import com.yoao.plugin.system.dto.Base64FileUploadRequest;
import com.yoao.plugin.system.service.FileStorageDomainService;
import com.yoao.plugin.system.vo.FileUploadView;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 公共文件上传控制器。
 */
@RestController
@RequestMapping("/api/common/files")
@AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE}, sign = false)
public class CommonFileController {

    @Autowired
    private FileStorageDomainService fileStorageDomainService;

    /**
     * 上传公共文件。
     */
    @PostMapping("/upload")
    @Operation(summary = "上传公共文件")
    public ApiResponse<FileUploadView> upload(@RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(fileStorageDomainService.uploadCommon(file));
    }

    /**
     * 通过 Base64 上传公共文件。
     */
    @PostMapping("/upload/base64")
    @Operation(summary = "通过 Base64 上传公共文件")
    public ApiResponse<FileUploadView> uploadBase64(@Valid @RequestBody Base64FileUploadRequest request) {
        return ApiResponse.ok(fileStorageDomainService.uploadCommonBase64(request));
    }

    /**
     * 上传公共文件。
     */
    @PostMapping("/uploadVideo")
    @Operation(summary = "上传视频")
    public ApiResponse<FileUploadView> uploadVideo(@RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(fileStorageDomainService.uploadVideo(file));
    }
}