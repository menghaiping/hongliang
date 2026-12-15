package com.yoao.plugin.hl.controller.onlineStudy;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.common.CodeListRequest;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.onlineStudy.*;
import com.yoao.plugin.hl.service.onlineStudy.MaterialManagementServiceImpl;
import com.yoao.plugin.hl.vo.onlineStudy.GetMaterialManagementResp;
import com.yoao.plugin.hl.vo.onlineStudy.MaterialManagementListResp;
import com.yoao.plugin.hl.vo.onlineStudy.MaterialManagementTreeResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 素材管理 前端控制器
 * </p>
 *
 * @author tdd
 * @since 2026-10-19
 */
@RestController
@RequestMapping("/api/material/management")
@Tag(name = "素材管理")
@Slf4j
public class MaterialManagementController extends BaseController {
    @Autowired
    private MaterialManagementServiceImpl materialManagementService;

    @Operation(summary = "新增素材管理", description = "新增素材管理类目/素材")
    @PostMapping(value = "/addMaterialManagement")
    public ApiResponse<Boolean> addMaterialManagement(@RequestBody AddMaterialManagementReq req) {
        req.setUserId(getCurrentAdminUserId());
        return ApiResponse.ok(materialManagementService.addMaterialManagement(req));
    }

    @Operation(summary = "素材管理树状图", description = "查询素材管理类目/素材树状结构")
    @PostMapping(value = "/getMaterialManagementTree")
    public ApiResponse<List<MaterialManagementTreeResp>> getMaterialManagementTree(@RequestBody BaseRequest req) {
        return ApiResponse.ok(materialManagementService.getMaterialManagementTree());
    }

    @Operation(summary = "修改素材管理", description = "根据code修改category_name")
    @PostMapping(value = "/updateMaterialManagement")
    public ApiResponse<Boolean> updateMaterialManagement(@RequestBody UpdateMaterialManagementReq req) {
        req.setUserId(getCurrentAdminUserId());
        return ApiResponse.ok(materialManagementService.updateMaterialManagement(req));
    }

    @Operation(summary = "删除素材管理层级", description = "根据code删除层级及其下所有子节点/素材")
    @PostMapping(value = "/deleteMaterialManagementLayer")
    public ApiResponse<Boolean> deleteMaterialManagementLayer(@RequestBody CodeRequest req) {
        req.setUserId(getCurrentAdminUserId());
        return ApiResponse.ok(materialManagementService.deleteMaterialManagementLayer(req));
    }

    @Operation(summary = "删除素材", description = "根据code删除单个素材")
    @PostMapping(value = "/deleteMaterialManagement")
    public ApiResponse<Boolean> deleteMaterialManagement(@RequestBody CodeListRequest req) {
        req.setUserId(getCurrentAdminUserId());
        return ApiResponse.ok(materialManagementService.deleteMaterialManagement(req));
    }

    @Operation(summary = "素材管理详情", description = "根据code查询素材管理详情")
    @PostMapping(value = "/getMaterialManagement")
    public ApiResponse<GetMaterialManagementResp> getMaterialManagement(@RequestBody CodeRequest req) {
        return ApiResponse.ok(materialManagementService.getMaterialManagementByCode(req.getCode()));
    }

    @Operation(summary = "迁移素材管理")
    @PostMapping(value = "/moveMaterialManagement")
    public ApiResponse<Boolean> moveMaterialManagement(@RequestBody MoveMaterialManagementReq req) {
        req.setUserId(getCurrentAdminUserId());
        return ApiResponse.ok(materialManagementService.moveMaterialManagement(req));
    }

    @Operation(summary = "素材列表", description = "根据节点code分页查询直接挂在该节点下的素材信息")
    @PostMapping(value = "/getMaterialListByCode")
    public ApiResponse<IPage<MaterialManagementListResp>> getMaterialListByCode(@RequestBody GetMaterialListByCodeReq req) {
        return ApiResponse.ok(materialManagementService.getMaterialListByCode(req));
    }

    @Operation(summary = "修改素材封面图", description = "根据code修改素材封面图")
    @PostMapping(value = "/updateMaterialManagementCover")
    public ApiResponse<Boolean> updateMaterialManagementCover(@RequestBody UpdateMaterialManagementCoverReq req) {
        req.setUserId(getCurrentAdminUserId());
        return ApiResponse.ok(materialManagementService.updateMaterialManagementCover(req));
    }
}
