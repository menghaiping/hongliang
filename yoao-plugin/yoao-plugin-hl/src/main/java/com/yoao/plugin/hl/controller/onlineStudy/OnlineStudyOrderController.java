package com.yoao.plugin.hl.controller.onlineStudy;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.excel.util.ExcelUtil;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.onlineStudy.AddBuyerRemarksReq;
import com.yoao.plugin.hl.dto.onlineStudy.DelelteBuyerRemarksReq;
import com.yoao.plugin.hl.dto.onlineStudy.GetOnlineOrderPageReq;
import com.yoao.plugin.hl.service.order.StudyOrderServiceImpl;
import com.yoao.plugin.hl.vo.order.ExportOnlineOrderPageResp;
import com.yoao.plugin.hl.vo.order.GetOnlineOrderDetailResp;
import com.yoao.plugin.hl.vo.order.GetOnlineOrderPageResp;
import com.yoao.plugin.hl.vo.order.GetOnlineOrderTotalResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @Author: yqp
 * @Date: 2021/1/4 10:37
 */
@RestController
@RequestMapping("/api/online/order")
@Tag(name = "ORDER - 线上课程订单")
public class OnlineStudyOrderController extends BaseController {

    @Autowired
    private StudyOrderServiceImpl studyOrderService;

    //@Operation(summary = "线上课程订单-录单")
    //@PostMapping(value = "/addOnlineStudyOrder")
    //public ResponseEntity<AddStudyOrderResp> addOnlineStudyOrder(@RequestBody AddOnlineStudyOrderReq req) {
    //    return ApiResponse.ok(studyOrderService.addOnlineStudyOrder(req));
    //}

    @Operation(summary = "线上课程订单列表")
    @PostMapping(value = "/getOnlineOrderPage")
    public ApiResponse<IPage<GetOnlineOrderPageResp>> getOnlineOrderPage(@RequestBody GetOnlineOrderPageReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(studyOrderService.getOnlineOrderPage(req));
    }

    @Operation(summary = "线上课程订单统计接口")
    @PostMapping(value = "/getOnlineOrderTotal")
    public ResponseEntity<GetOnlineOrderTotalResp> getOnlineOrderTotal(@RequestBody GetOnlineOrderPageReq req) {
        return ResponseEntity.ok(studyOrderService.getOnlineOrderTotal(req));
    }


    @Operation(summary = "线上课程订单详情")
    @PostMapping(value = "/getOnlineOrderDetail")
    public ApiResponse<GetOnlineOrderDetailResp> getOnlineOrderDetail(@RequestBody CodeRequest req) {
        return ApiResponse.ok(studyOrderService.getOnlineOrderDetail(req));
    }
    //
    //@Operation(summary = "测试发送报名成功消息")
    //@GetMapping(value = "/sendOnlineStudyOrderMsg")
    //public ResponseEntity<Boolean> sendOnlineStudyOrderMsg(CodeEntity req) {
    //    studyOrderService.sendPaidSuccessMag(req.getCode());
    //    return ApiResponse.ok(Boolean.TRUE);
    //}
    //@AuthSystem(system = {AuthSystemType.MOBILE,AuthSystemType.ADMIN})
    //@Operation(summary = "报名编辑信息查询 - 订单新增(参数为交易流水号)", notes = "线上课程课程报名人订单")
    //@GetMapping(value = "/getOnlineStudyOrder")
    //public ResponseEntity<AddOnlineStudyOrderResp> getOnlineStudyOrder(CodeEntity req) {
    //    return ApiResponse.ok(studyOrderService.getOnlineStudyOrder(req));
    //}
    //
    //@Operation(summary = "线上课程订单-录单修改")
    //@PostMapping(value = "/updateOnlineStudyOrder")
    //public ResponseEntity<AddStudyOrderResp> updateOnlineStudyOrder(@RequestBody UpdateOnlineStudyOrderReq req) {
    //    return ApiResponse.ok(studyOrderService.updateOnlineStudyOrder(req));
    //}
    //
    @Operation(summary = "导出音视频订单")
    @PostMapping(value = "/exportOnlineOrderPage")
    public void exportOnlineOrderPage(@RequestBody GetOnlineOrderPageReq req, HttpServletResponse response) throws Exception {
        req.setUserId(this.getCurrentAdminUserId());
        List<ExportOnlineOrderPageResp> exportAnswerGradeResp = studyOrderService.exportOnlineOrderPage(req);
        ExcelUtil.exportFun(response, "导出音视频订单", ExportOnlineOrderPageResp.class, exportAnswerGradeResp);
    }
    @Operation(summary = "添加备注")
    @PostMapping(value = "/addBuyerRemarks")
    public ApiResponse<Boolean> addBuyerRemarks(@RequestBody AddBuyerRemarksReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(studyOrderService.addBuyerRemarks(req));
    }
    @Operation(summary = "修改备注")
    @PostMapping(value = "/updateBuyerRemarks")
    public ApiResponse<Boolean> updateBuyerRemarks(@RequestBody AddBuyerRemarksReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        return ApiResponse.ok(studyOrderService.updateBuyerRemarks(req));
    }

    @Operation(summary = "删除备注")
    @DeleteMapping(value = "/deleteBuyerRemarks")
    public ApiResponse<Boolean> deleteBuyerRemarks(@Validated DelelteBuyerRemarksReq req) {
        return ApiResponse.ok(studyOrderService.deleteBuyerRemarks(req));
    }
}
