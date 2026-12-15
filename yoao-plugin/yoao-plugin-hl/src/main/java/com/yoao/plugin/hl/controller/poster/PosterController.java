package com.yoao.plugin.hl.controller.poster;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.MobileAuthMode;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.poster.PosterCreateRequest;
import com.yoao.plugin.hl.service.poster.PosterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/**
 * @ClassName PosterController
 * @Author CYS
 * @Date 2026/7/17 19:33
 * @Description
 **/
@RestController
@RequestMapping("/api/poster")
@Tag(name = "poster", description = "海报")
@AuthSystem
public class PosterController extends BaseController {

    @Autowired
    private PosterService posterService;

    @PostMapping("/create")
    @Operation(summary = "创建海报")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    public ApiResponse<String> create(@Valid @RequestBody PosterCreateRequest request) {
        return ApiResponse.ok(posterService.create(request, getCurrentMobileUserId()));
    }
}
