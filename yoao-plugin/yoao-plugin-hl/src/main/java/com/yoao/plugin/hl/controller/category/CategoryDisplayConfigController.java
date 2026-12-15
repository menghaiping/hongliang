package com.yoao.plugin.hl.controller.category;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.category.AddCategoryDisplayConfigReq;
import com.yoao.plugin.hl.dto.category.GetCategoryDisplayConfigPageReq;
import com.yoao.plugin.hl.dto.category.UpdateCategoryDisplayConfigReq;
import com.yoao.plugin.hl.service.category.CategoryDisplayConfigServiceImpl;
import com.yoao.plugin.hl.vo.category.GetCategoryDisplayConfigDtlResp;
import com.yoao.plugin.hl.vo.category.GetCategoryDisplayConfigPageResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * <p>
 * 展示类目配置 前端控制器
 * </p>
 *
 * @author myk
 * @since 2020-11-24
 */
@RestController
@RequestMapping("/api/categoryDisplayConfig")
@Tag(name = "CATEGORY - 展示类目配置")
public class CategoryDisplayConfigController extends BaseController {


    @Autowired
    private CategoryDisplayConfigServiceImpl categoryDisplayConfigService;


    @Operation(summary = "查询展示类目配置 ", description = "展示类目配置")
    @GetMapping(value = "/getCategoryDisplayConfigPage")
    public ApiResponse<IPage<GetCategoryDisplayConfigPageResp>> getCategoryDisplayConfigPage(GetCategoryDisplayConfigPageReq req) {
        return ApiResponse.ok(categoryDisplayConfigService.getCategoryDisplayConfigPage(req));
    }


    @Operation(summary = "新增展示类目配置", description = "展示类目配置")
    @PostMapping(value = "/addCategoryDisplayConfig")
    public ApiResponse<Boolean> addCategoryDisplayConfig(@RequestBody AddCategoryDisplayConfigReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(categoryDisplayConfigService.addCategoryDisplayConfig(req));
    }


    @Operation(summary = "获取展示类目配置详情", description = "展示类目配置")
    @GetMapping(value = "/getCategoryDisplayConfigDtl")
    public ApiResponse<GetCategoryDisplayConfigDtlResp> getCategoryDisplayConfigDtl(CodeRequest req) {
        GetCategoryDisplayConfigDtlResp resp = categoryDisplayConfigService.getCategoryDisplayConfigDtl(req.getCode());
        return ApiResponse.ok(resp);
    }


    @Operation(summary = "修改展示类目配置", description = "展示类目配置")
    @PutMapping(value = "/updateCategoryDisplayConfig")
    public ApiResponse<Boolean> updateCategoryDisplayConfig(@RequestBody @Valid UpdateCategoryDisplayConfigReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(categoryDisplayConfigService.updateCategoryDisplayConfig(req));
    }


    @Operation(summary = "删除展示类目配置", description = "展示类目配置")
    @DeleteMapping(value = "/deleteCategoryDisplayConfig")
    public ApiResponse<Boolean> deleteCategoryDisplayConfig(CodeRequest req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(categoryDisplayConfigService.deleteCategoryDisplayConfig(req.getCode(), req.getUserId()));
    }


//    优先级最低
//    @ApiAnnotation()
//    @Operation(summary = "复制类目", description = "展示类目")
//    @GetMapping(value = "/copyCategoryConfig")
//    public ApiResponse<Boolean> copyCategoryConfig(CopyCategoryDisplayReq req) {
//        return ApiResponse.ok(categoryDisplayConfigService.copyCategoryConfig(req));
//    }


}
