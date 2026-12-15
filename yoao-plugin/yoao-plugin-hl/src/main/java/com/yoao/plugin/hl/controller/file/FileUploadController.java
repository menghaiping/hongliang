package com.yoao.plugin.hl.controller.file;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.file.GetFirstVideoImgReq;
import com.yoao.plugin.hl.dto.file.GetVideoTimeReq;
import com.yoao.plugin.hl.dto.file.UploadByStreamReq;
import com.yoao.plugin.hl.service.file.FileUploadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author tdd
 * @data 2026/9/20 17:00
 */

@RestController
@RequestMapping("/api/file")
@AuthSystem
@Tag(name = "file", description = "文件管理")
public class FileUploadController extends BaseController {
    @Autowired
    private FileUploadService fileUploadService;

    @AuthSystem(sign = false)
    @Operation(description = "上传和压缩文件")
    @RequestMapping(value = "/uploadAndCompressFile", method = RequestMethod.POST,consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<String> uploadAndCompressFile(@RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(fileUploadService.uploadAndCompressFile(file));
    }

    @AuthSystem(sign = false)
    @Operation(summary = "文件上传ByStream")
    @RequestMapping(value = "/uploadByStream", method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<String> uploadByStream(@RequestParam("file") MultipartFile file, UploadByStreamReq req) {
        return ApiResponse.ok(fileUploadService.uploadByStream(file, req));
    }

    @AuthSystem(sign = false)
    @Operation(summary = "获取音视频时长")
    @GetMapping(value = "/getVideoTime")
    public ApiResponse<Long> getVideoTime(@Validated GetVideoTimeReq req) {
        return ApiResponse.ok(fileUploadService.getVideoTime(req.getVideoUrl()));
    }

    @AuthSystem(sign = false)
    @Operation(summary = "获取视频封面图片")
    @GetMapping(value = "/getFirstVideoImg")
    public ApiResponse<String> getFirstVideoImg(@Validated GetFirstVideoImgReq req) {
        return ApiResponse.ok(fileUploadService.getFirstVideoImg(req));
    }
}
