package com.yoao.plugin.hl.controller.onlineStudy;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.common.CodeListRequest;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.excel.util.ExcelUtil;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.onlineStudy.*;
import com.yoao.plugin.hl.service.onlineStudy.OnlineStudyServiceImpl;
import com.yoao.plugin.hl.vo.onlineStudy.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * <p>
 * 线上学习 前端控制器
 * </p>
 *
 * @author xl
 * @since 2020-09-11
 */
@RestController
@RequestMapping("/api/onlineStudy")
@Tag(name = "STUDY - 线上课程")
@Slf4j
public class OnlineStudyController extends BaseController {

    @Autowired
    private OnlineStudyServiceImpl onlineStudyService;


    @Operation(summary = "获得线上课程列表", description = "线上课程")
    @PostMapping(value = "/getOnlineStudyPage")
    public ApiResponse<IPage<GetOnlineStudyOnlinePageView>> getOnlineStudyPage(@RequestBody GetOnlineStudyPageReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(onlineStudyService.getOnlineStudyPage(req));
    }

    @Operation(summary = "导出线上课程列表")
    @PostMapping(value = "/exportOnlineStudy")
    public void exportOnlineStudy(@RequestBody GetOnlineStudyPageReq req, HttpServletResponse response) throws Exception {
        List<ExportOnlineStudyResp> exportList = onlineStudyService.exportOnlineStudy(req);
        ExcelUtil.exportFun(response, "线上课程列表", ExportOnlineStudyResp.class, exportList);
    }


    @Operation(summary = "获得线上课程详情 - 基本信息", description = "线上课程")
    @GetMapping(value = "/getOnlineStudy")
    public ApiResponse<GetOnlineStudyDetailView> getOnlineStudy(CodeRequest req) {
        req.setUserId(this.getCurrentAdminUserId());
        GetOnlineStudyDetailView resp = onlineStudyService.getOnlineStudyById(req.getCode());
        return ApiResponse.ok(resp);
    }

    @Operation(summary = "获得线上课程详情 - 课程资源", description = "线上课程")
    @GetMapping(value = "/getOnlineStudyResources")
    public ApiResponse<GetOnlineStudyResourcesDetailView> getOnlineStudyResources(GetOnlineStudyResourcesDetailReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(onlineStudyService.getOnlineStudyResources(req));
    }

    @Operation(summary = "删除线上课程", description = "线上课程")
    @PostMapping(value = "/delStudyOnline")
    public ApiResponse<Boolean> delStudyOnline(@RequestBody CodeListRequest req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(onlineStudyService.deleteStudyOnlineBatch(req));
    }

    @Operation(summary = "批量修改线上课程上下架状态")
    @PutMapping(value = "/updateStudyOnlineStatusList")
    public ApiResponse<Boolean> updateStudyOnlineStatusList(@RequestBody UpdateOnlineStudyStatusListReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(onlineStudyService.updateStudyOnlineStatusList(req, this.getCurrentAdminUser().getCustomerCode()));
    }


    @Operation(summary = "获得线上课程订单产品信息", description = "线上课程")
    @PostMapping(value = "/getStudyOrderProduct")
    public ApiResponse<GetOrderProductView> getStudyOrderProduct(@RequestBody GetOrderProductReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(onlineStudyService.getStudyOrderProducts(req));
    }


    @Operation(summary = "定时上架", description = "线上课程")
    @PutMapping(value = "/jobOnlineStudyOnline")
    public ApiResponse<Integer> jobOnlineStudyOnline(BaseRequest baseEntity) {
        baseEntity.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(onlineStudyService.jobOnlineStudyOnline(baseEntity.getUserId()));
    }

    @Operation(summary = "获得线上课程选择列表", description = "线上课程")
    @PostMapping(value = "/getOnlineStudySelectPage")
    public ApiResponse<IPage<GetOnlineStudySelectView>> getOnlineStudySelectPage(@RequestBody GetOnlineStudySelectReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(onlineStudyService.getStudyOnlineSelectPage(req));
    }

    @Operation(summary = "线上课程操作记录", description = "线上课程")
    @PostMapping(value = "/onlineStudyOperatingRecord")
    public ApiResponse<IPage<GetOnlineStudyOperatingRecordView>> onlineStudyOperatingRecord(@RequestBody OnlineStudyOperatingRecordReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(onlineStudyService.onlineStudyOperatingRecord(req));
    }

    @Operation(summary = "获取线上课程学习数据计数图表数据", description = "线上课程")
    @PostMapping(value = "/getOnlineStudyChar")
    public ApiResponse<List<GetOnlineStudyCharResp>> getOnlineStudyChar(@RequestBody GetOnlineStudyCharReq req) {
        return ApiResponse.ok(onlineStudyService.getOnlineStudyChar(req));
    }
}
