package com.yoao.plugin.hl.controller.category;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.CodeListRequest;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.category.*;
import com.yoao.plugin.hl.service.category.CategoryDisplayServiceImpl;
import com.yoao.plugin.hl.vo.category.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

/**
 * <p>
 * 展示类目 前端控制器
 * </p>
 *
 * @author myk
 * @since 2020-11-23
 */
@RestController
@RequestMapping("/api/categoryDisplay")
@Tag(name = "CATEGORY - 展示类目")
@AuthSystem
public class CategoryDisplayController extends BaseController {
    @Autowired
    private CategoryDisplayServiceImpl categoryDisplayService;


    @Operation(summary = "查询展示类目树", description = "展示类目")
    @GetMapping(value = "/getCategoryDisplay")
    public ApiResponse<List<GetCategoryDisplayResp>> getCategoryDisplay(CodeRequest req) {
        return ApiResponse.ok(categoryDisplayService.getCategoryDisplay(req.getCode()));
    }

    @Operation(summary = "查询展示类目树", description = "展示类目")
    @GetMapping(value = "/getCategoryDisplayNoAuth")
    @AuthSystem(login = false, sign = false, timestamp = false)
    public ApiResponse<List<GetCategoryDisplayResp>> getCategoryDisplayNoAuth(CodeRequest req) {
        return ApiResponse.ok(categoryDisplayService.getCategoryDisplay(req.getCode()));
    }

    @Operation(summary = "查询展示类目树(剔除没有关联商品的类目节点)", description = "展示类目")
    @GetMapping(value = "/getCategoryDisplaySimple")
    public ApiResponse<List<GetCategoryDisplayResp>> getCategoryDisplaySimple(CodeRequest req) {
        return ApiResponse.ok(categoryDisplayService.getCategoryDisplaySimple(req.getCode()));
    }

    @Operation(summary = "查询展示类目树(剔除没有关联商品的类目节点)", description = "展示类目")
    @GetMapping(value = "/getCategoryDisplaySimpleNoAuth")
    @AuthSystem(login = false, sign = false, timestamp = false)
    public ApiResponse<List<GetCategoryDisplayResp>> getCategoryDisplaySimpleNoAuth(CodeRequest req) {
        return ApiResponse.ok(categoryDisplayService.getCategoryDisplaySimple(req.getCode()));
    }

    @Operation(summary = "查询子级", description = "展示类目")
    @GetMapping(value = "/getCategoryDisplayChild")
    public ApiResponse<List<GetCategoryDisplayResp>> getCategoryDisplayChild(CodeRequest req) {
        return ApiResponse.ok(categoryDisplayService.getCategoryDisplayChild(req.getCode()));
    }


    @Operation(summary = "修改展示类目名称", description = "展示类目")
    @PutMapping(value = "/updateCategoryDisplayName")
    public ApiResponse<Boolean> updateCategoryDisplayName(@RequestBody UpdateCategoryDisplayNameReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(categoryDisplayService.updateCategoryDisplayName(req.getCode(), req.getName(), req.getImgIcon(), req.getUserId()));
    }

    @Operation(summary = "删除展示类目", description = "展示类目")
    @DeleteMapping(value = "/deleteCategoryDisplay")
    public ApiResponse<Boolean> deleteCategoryDisplay(CodeRequest req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(categoryDisplayService.deleteCategoryDisplay(req.getCode(), req.getUserId()));
    }


    @Operation(summary = "类目查询关联者", description = "删除前调用,传入类目code")
    @GetMapping(value = "/getAssociatedPerson")
    public ApiResponse<List<GetAssociatedPersonResp>> getAssociatedPerson(CodeRequest req) {
        return ApiResponse.ok(categoryDisplayService.getAssociatedPerson(req.getCode()));
    }


    @Operation(summary = "新增展示类目", description = "展示类目")
    @PostMapping(value = "/addCategoryDisplay")
    public ApiResponse<Long> addCategoryDisplay(@RequestBody AddCategoryDisplayReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(categoryDisplayService.addCategoryDisplay(req));
    }


    @Operation(summary = "关联内容下拉框", description = "展示类目")
    @GetMapping(value = "/getRelatedContent")
    public ApiResponse<List<GetRelatedContentResp>> getRelatedContent(GetRelatedContentReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(categoryDisplayService.getRelatedContent(req.getCategoryDisplayConfigCode()));
    }

    @Operation(summary = "移除关联内容", description = "展示类目")
    @DeleteMapping(value = "/deleteCategoryDisplayEntity")
    public ApiResponse<Boolean> deleteCategoryDisplayEntity(CodeRequest req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(categoryDisplayService.deleteCategoryDisplayEntity(req.getCode(), req.getUserId()));
    }


    @Operation(summary = "设置排序", description = "展示类目")
    @PostMapping(value = "/updateSort")
    public ApiResponse<Boolean> updateSort(@RequestBody UpdateSortReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(categoryDisplayService.updateSort(req.getCategoryDisplayEntityCode(), req.getSortNo(), req.getUserId()));
    }

    @Operation(summary = "查询排序是否已被设置,true为已经被设置", description = "展示类目")
    @PostMapping(value = "/querySortSet")
    public ApiResponse<Boolean> querySortSet(@RequestBody QuerySortSetReq req) {
        return ApiResponse.ok(categoryDisplayService.querySortSet(req.getCategoryDisplayCode(), req.getSortNo()));
    }

    @Operation(summary = "关联内容接口 ", description = "展示类目")
    @PostMapping(value = "/connectCategoryDisplayByContent")
    public ApiResponse<Boolean> connectCategoryDisplayByContent(@RequestBody ConnectCategoryDisplayByContentReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(categoryDisplayService.connectByCategoryDisplay(req));
    }

    
/*    @Operation(summary = "积分商品-线上课程-专栏展示类目-关联内容接口-内部调用")
    @PostMapping(value = "/pointsConnectCategoryDisplayByContent")
    public ApiResponse<Boolean> pointsConnectCategoryDisplayByContent(@RequestBody PointsConnectCategoryDisplayByContentReq req) {
        return ApiResponse.ok(categoryDisplayService.connectByCategoryDisplay(MapperCopyUtils.convertTo(req, ConnectCategoryDisplayByContentReq.class)));
    }*/


    @Operation(summary = "查看当前内容是否可以关联, 返回有冲突的 code", description = "展示类目")
    @PostMapping(value = "/checkConnectCategoryDisplayByContent")
    public ApiResponse<List<String>> checkConnectCategoryDisplayByContent(@RequestBody CheckConnectCategoryDisplayByContentReq req) {
        return ApiResponse.ok(categoryDisplayService.checkConnectCategoryDisplayByContent(req));
    }

    @Operation(summary = "获取所有类目配置 code和名称 父code:1202012111005038888092276", description = "展示类目")
    @GetMapping(value = "/getCategoryDisplayConfigList")
    public ApiResponse<List<GetRelatedContentResp>> getCategoryDisplayConfigList(CodeRequest req) {
        return ApiResponse.ok(categoryDisplayService.getCategoryDisplayConfigList(req.getCode()));
    }

    @Operation(summary = "获取类目配置,权限校验", description = "展示类目")
    @GetMapping(value = "/getCategoryConfigList")
    public ApiResponse<List<GetRelatedContentResp>> getCategoryConfigList(GetCategoryConfigListReq req) {
        return ApiResponse.ok(categoryDisplayService.getCategoryConfigList(req));
    }


    @Operation(summary = "关联类目的时候校验是否能够关联 ", description = "展示类目")
    @PostMapping(value = "/checkWhetherItCanBeAssociatedByCategory")
    public ApiResponse<Boolean> checkWhetherItCanBeAssociatedByCategory(@RequestBody CheckWhetherItCanBeAssociatedByCategoryReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(categoryDisplayService.checkWhetherItCanBeAssociatedByCategory(req));
    }


    //--------------------------------------------------展示类目查询列表---------------------------------------------------------


    @Operation(summary = "获取当前类目已关联的类目", description = "展示类目")
    @GetMapping(value = "/getCategoryByCategoryDisplay")
    public ApiResponse<List<GetCategoryByCategoryDisplayResp>> getCategoryByCategoryDisplay(CodeRequest req) {
        return ApiResponse.ok(categoryDisplayService.getCategoryByCategoryDisplay(req.getCode()));
    }

    @Operation(summary = "查询展示类目已经关联的关联列表,包含关联的类目", description = "展示类目")
    @GetMapping(value = "/getCategoryDisplayAssociationList")
    public ApiResponse<IPage<GetCategoryDisplayAssociationListResp>> getCategoryDisplayAssociationList(GetCategoryDisplayAssociationListReq req) {
        return ApiResponse.ok(categoryDisplayService.getCategoryDisplayAssociationList(req, null));
    }

    @Operation(summary = "查询展示类目已经关联的关联列表,包含关联的类目", description = "展示类目")
    @GetMapping(value = "/getCategoryDisplayAssociationListNoAuth")
    @AuthSystem(login = false, sign = false, timestamp = false)
    public ApiResponse<List<GetCategoryDisplayAssociationListNoAuthResp>> getCategoryDisplayAssociationListNoAuth(GetCategoryDisplayAssociationListReq req) {
        return ApiResponse.ok(categoryDisplayService.getCategoryDisplayAssociationListNoAuth(req, null));
    }

    @Operation(summary = "分页查询当前类目关联的所有实体,包含被关联的类目下的实体", description = "展示类目")
    @GetMapping(value = "/pageQueryCategoryEntity")
    public ApiResponse<IPage<PageQueryCategoryEntityResp>> pageQueryCategoryEntity(PageQueryCategoryEntityReq req) {
        return ApiResponse.ok(categoryDisplayService.pageQueryCategoryEntity(req));
    }

    @Operation(summary = "查询关联类目的内容,不包含关联的类目", description = "展示类目")
    @GetMapping(value = "/getCategoryDisplayAssociationListByCategoryCodeAndType")
    public ApiResponse<IPage<GetCategoryDisplayAssociationListResp>> getCategoryDisplayAssociationListByCategoryCodeAndType(GetCategoryDisplayAssociationListByCategoryCodeAndTypeReq req) {
        return ApiResponse.ok(categoryDisplayService.getCategoryDisplayAssociationListByCategoryCodeAndType(req));
    }
    //------------------------------------------------------------------------------------------------------------------

    @Operation(summary = "关联类目 ", description = "展示类目")
    @PostMapping(value = "/connectCategoryDisplayByCategory")
    public ApiResponse<Boolean> connectCategoryDisplayByCategory(@RequestBody ConnectCategoryDisplayByCategoryReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(categoryDisplayService.connectCategoryDisplayByCategory(req.getCategoryDisplayCode(), req.getList(), req.getUserId()));
    }


    @Operation(summary = "查询类目,列表结构,无递归,根据关联内容", description = "展示类目")
    @PostMapping(value = "/getCategoryListByProduct")
    public ApiResponse<List<GetCategoryListByProductResp>> getCategoryListByProduct(@RequestBody CodeListRequest req) {
        return ApiResponse.ok(categoryDisplayService.getCategoryListByProduct(req));
    }


    @Operation(summary = "设置同步", description = "展示类目")
    @PostMapping(value = "/setUpSynchronization")
    public ApiResponse<Boolean> setUpSynchronization(@RequestBody SetUpSynchronizationReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(categoryDisplayService.setUpSynchronization(req));
    }


    @Operation(summary = "定时任务同步展示类目", description = "展示类目")
    @PutMapping(value = "/jobCategoryDisplaySynchronization")
    public ApiResponse<Boolean> jobCategoryDisplaySynchronization() {
        return ApiResponse.ok(categoryDisplayService.jobCategoryDisplaySynchronization());
    }


    @Operation(summary = "获取类目名称", description = "展示类目")
    @PostMapping(value = "/getCategoryNameByCodeList")
    public ApiResponse<List<QueryChildrenCategoryByCodeResp>> getCategoryNameByCodeList(@RequestBody CodeListRequest req) {
        return ApiResponse.ok(categoryDisplayService.getCategoryNameByCodeList(req.getCodes()));
    }


    //---------------------------------------------------私人定制-------------------------------------------------------------

    @Operation(summary = "分页查询当前类目关联的所有实体,包含被关联的类目下的实体-  私人定制 -", description = "展示类目")
    @GetMapping(value = "/pageCategoryEntityOfflineCategoryByPersonalTailor")
    public ApiResponse<IPage<PageCategoryEntityOfflineCategoryResp>> pageCategoryEntityOfflineCategory(PageQueryCategoryEntityReq req) {
        return ApiResponse.ok(categoryDisplayService.pageCategoryEntityOfflineCategory(req));
    }


    @Operation(summary = "根据类目配置code获取所有的关联内容的code", description = "展示类目")
    @GetMapping(value = "/getProductCodeByCategoryDisplayProductCode")
    public ApiResponse<List<String>> getProductCodeByCategoryDisplayProductCode(GetProductCodeByCategoryDisplayProductCodeReq req) {
        return ApiResponse.ok(categoryDisplayService.getProductCodeByCategoryDisplayProductCode(req));
    }


    @Operation(summary = "根据类目配置code获取所有的关联内容的code", description = "展示类目")
    @GetMapping(value = "/getProductCodeByCategoryDisplayConfigCode")
    public ApiResponse<List<GetProductCodeByCategoryDisplayConfigCodeResp>> getProductCodeByCategoryDisplayConfigCode(GetProductCodeByCategoryDisplayProductCodeReq req) {
        return ApiResponse.ok(categoryDisplayService.getProductCodeByCategoryDisplayConfigCode(req));
    }


    @Operation(summary = "根据展示类目某节点查询下面所有节点(向下递归)", description = "展示类目")
    @GetMapping(value = "/getAllCategoryCodeByDisplayCategoryCode")
    public ApiResponse<List<String>> getAllCategoryCodeByDisplayCategoryCode(CodeRequest req) {
        return ApiResponse.ok(categoryDisplayService.getAllCategoryCodeByDisplayCategoryCode(req));

    }


    //----------------------------------------------------------------------------------------------------------------------


    @Operation(summary = "根据categoryConfigCode获取所有的categoryCode", description = "展示类目")
    @GetMapping(value = "/getCategoryCodeByCategoryConfigCode")
    public ApiResponse<List<String>> getCategoryCodeByCategoryConfigCode(CodeRequest req) {
        return ApiResponse.ok(categoryDisplayService.getCategoryCodeByCategoryConfigCode(req.getCode()));
    }


    @Operation(summary = "产品库撤销关联后重新同步战术类目数据", description = "展示类目")
    @PostMapping(value = "/resynchronizeByProductLibrary")
    public ApiResponse<Boolean> resynchronizeByProductLibrary(@RequestBody ResynchronizeByProductLibraryReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(categoryDisplayService.resynchronizeByProductLibrary(req));
    }


    @Operation(summary = "获取当前展示类目节点下关联的所有产品(包含展示类目节点, 包含关联类目的数据)")
    @GetMapping(value = "/getProductCodeByCategoryDisplayCode")
    public ApiResponse<List<String>> getProductCodeByCategoryDisplayCode(CodeRequest req) {
        return ApiResponse.ok(categoryDisplayService.getProductCodeByCategoryDisplayCode(req.getCode()));
    }


    @Operation(summary = "根据产品code 查询展示类目信息")
    @GetMapping(value = "/getCategoryDisplayByProductCode")
    public ApiResponse<List<GetGoodsCategoryListResp>> getCategoryDisplayByProductCode(CodeRequest req) {
        return ApiResponse.ok(categoryDisplayService.getCategoryDisplayByProductCode(req.getCode()));
    }

    @Operation(summary = "查询展示类目已经关联的关联列表", description = "向下递归")
    @GetMapping(value = "/getCategoryDisplayAllStudyOnline")
    public ApiResponse<List<GetCategoryDisplayAssociationListNoAuthResp>> getCategoryDisplayAllStudyOnline(GetCategoryDisplayAllStudyOnlineReq req) throws IOException {
        return ApiResponse.ok(categoryDisplayService.getCategoryDisplayAllStudyOnline(req));
    }


    @Operation(summary = "绑定类目-内部调用")
    @PostMapping(value = "/addRelateCategoryDisplay")
    public ApiResponse<Boolean> addRelateCategoryDisplay(@RequestBody AddRelateCategoryDisplayReq req) {
        return ApiResponse.ok(categoryDisplayService.connectByCategoryDisplay(CopierCopyUtils.convertTo(req, ConnectCategoryDisplayByContentReq.class)));
    }
}
