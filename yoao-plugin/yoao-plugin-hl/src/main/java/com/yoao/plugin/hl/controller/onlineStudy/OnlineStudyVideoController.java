package com.yoao.plugin.hl.controller.onlineStudy;


import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.onlineStudy.AddOnlineStudyVideoReq;
import com.yoao.plugin.hl.dto.onlineStudy.UpdateOnlineStudyVideoReq;
import com.yoao.plugin.hl.entity.onlineStudy.OnlineStudyEntity;
import com.yoao.plugin.hl.service.onlineStudy.OnlineStudyVideoServiceImpl;
import com.yoao.plugin.hl.vo.onlineStudy.GetOnlineStudyVideoForEditView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * <p>
 * 音视频 前端控制器
 * </p>
 *
 * @author myk
 * @since 2020-09-14
 */
@RestController
@RequestMapping("/api/onlineStudyVideo")
@Tag(name = "STUDY - 线上课程音视频")
public class OnlineStudyVideoController extends BaseController {
    @Autowired
    private OnlineStudyVideoServiceImpl onlineStudyVideoService;

    @Operation(summary = "新增线上课程---音视频单课", description = "线上课程")
    @PostMapping(value = "/addStudyOnlineVideo")
    public ApiResponse<Long> addStudyOnlineVideo(@RequestBody @Valid AddOnlineStudyVideoReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        OnlineStudyEntity onlineStudyEntity = onlineStudyVideoService.addStudyOnlineVideo(req,
                this.getCurrentAdminUserId(), this.getCurrentAdminUser().getCustomerCode());
        return ApiResponse.ok(onlineStudyEntity.getId());
    }
    @AuthSystem(login = false,sign = false)
    @Operation(summary = "获取线上课程详情---音视频单课--修改页", description = "线上课程")
    @GetMapping(value = "/getStudyOnlineVideoEdit")
    public ApiResponse<GetOnlineStudyVideoForEditView> getStudyOnlineVideoEdit(CodeRequest req) {
        req.setUserId(getCurrentAdminUserId());
        GetOnlineStudyVideoForEditView resp = onlineStudyVideoService.getOnlineStudyVideoEditResp(req.getCode());
        return ApiResponse.ok(resp);
    }

    @Operation(summary = "修改线上课程")
    @PutMapping(value = "/updateStudyOnlineVideoEdit")
    public ApiResponse<String> updateStudyOnlineVideoEdit(@RequestBody @Valid UpdateOnlineStudyVideoReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        onlineStudyVideoService.updateStudyOnlineVideo(req,
                this.getCurrentAdminUserId(), this.getCurrentAdminUser().getCustomerCode());
        return ApiResponse.ok(req.getCode());
    }

}
