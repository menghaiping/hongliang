package com.yoao.plugin.hl.controller.onlineStudy;


import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.onlineStudy.AddOnlineStudyArticleReq;
import com.yoao.plugin.hl.dto.onlineStudy.UpdateOnlineStudyArticleReq;
import com.yoao.plugin.hl.entity.onlineStudy.OnlineStudyEntity;
import com.yoao.plugin.hl.service.onlineStudy.OnlineStudyArticleServiceImpl;
import com.yoao.plugin.hl.vo.onlineStudy.GetOnlineStudyArticleForEditView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * <p>
 * 线上学习图文 前端控制器
 * </p>
 *
 * @author xl
 * @since 2020-09-14
 */
@RestController
@RequestMapping("/api/onlineStudyArticle")
@Tag(name = "STUDY - 线上课程图文")
public class OnlineStudyArticleController extends BaseController {
    @Autowired
    private OnlineStudyArticleServiceImpl onlineStudyArticleService;


    @Operation(summary = "新增线上课程---图文单课")
    @PostMapping(value = "/addStudyOnlineArticle")
    public ApiResponse<Long> addStudyOnlineArticle(@RequestBody @Valid AddOnlineStudyArticleReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        OnlineStudyEntity onlineStudyDO = onlineStudyArticleService.addStudyOnlineArticle(req, this.getCurrentAdminUserId(),
                this.getCurrentAdminUser().getCustomerCode());
        return ApiResponse.ok(onlineStudyDO.getId());
    }


    @Operation(summary = "获取线上课程详情---图文单课--修改页", description = "线上课程")
    @GetMapping(value = "/getStudyOnlineArticleForEdit")
    public ApiResponse<GetOnlineStudyArticleForEditView> getStudyOnlineArticleForEdit(CodeRequest req) {
        req.setUserId(this.getCurrentAdminUserId());
        GetOnlineStudyArticleForEditView resp = onlineStudyArticleService.getOnlineStudyArticleForEdit(req.getCode());
        return ApiResponse.ok(resp);
    }

    @Operation(summary = "修改线上课程---图文单课")
    @PutMapping(value = "/updateStudyOnlineArticle")
    public ApiResponse<String> updateStudyOnlineArticle(@RequestBody @Valid UpdateOnlineStudyArticleReq req) {
        req.setUserId(this.getCurrentAdminUserId());
        onlineStudyArticleService.updateStudyOnlineArticle(req, this.getCurrentAdminUser().getCustomerCode());
        return ApiResponse.ok(req.getCode());
    }
}
