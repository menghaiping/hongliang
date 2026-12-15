package com.yoao.boot.plugin;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.MobileAuthMode;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.common.CommonMessageResolver;
import com.yoao.boot.common.PageResult;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/plugins")
public class PluginController {

    private final PluginManager pluginManager;
    private final CommonMessageResolver messageResolver;

    public PluginController(PluginManager pluginManager, CommonMessageResolver messageResolver) {
        this.pluginManager = pluginManager;
        this.messageResolver = messageResolver;
    }

    @GetMapping
    public ApiResponse<PageResult<PluginSummary>> list(@Valid PluginPageRequest request) {
        return ApiResponse.ok(pluginManager.pagePluginSummaries(
            request.getPageNum(),
            request.getPageSize(),
            request.getId(),
            request.getName()
        ));
    }

    @GetMapping("/{pluginId}")
    public ApiResponse<PluginDetailView> detail(@PathVariable String pluginId) {
        PluginDetailView detail = pluginManager.getPluginDetail(pluginId);
        if (detail == null) {
            throw new BizException("error.plugin.not-found", pluginId);
        }
        return ApiResponse.ok(detail);
    }

    @PostMapping("/reload")
    @AuthSystem(system = AuthSystemType.MOBILE, modes = MobileAuthMode.APP_SECRET, sign = false)
    public ApiResponse<List<PluginSummary>> reload() {
        return ApiResponse.ok(messageResolver.message("success.plugin.reload"), pluginManager.reload());
    }
}
