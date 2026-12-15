package com.yoao.plugin.hl.controller.title.web;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.entity.BaseEntity;
import com.yoao.boot.excel.util.ExcelUtil;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.title.req.*;
import com.yoao.plugin.hl.service.title.VoteService;
import com.yoao.plugin.hl.vo.title.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author tdd
 * @since 2024-01-24
 */
@RestController
@RequestMapping("/api/vote")
@AuthSystem
@Tag(name = "vote", description = "问卷管理")
public class VoteController extends BaseController {
    @Autowired
    private VoteService voteService;

    @PostMapping(value = "/addVote")
    @Operation(summary = "添加问卷")
    public ApiResponse<Boolean> addVote(@RequestBody AddVoteReq req) {
        return ApiResponse.ok(voteService.addVote(req,getCurrentAdminUserId()));
    }
    @PostMapping(value = "/updateVote")
    @Operation(summary = "修改问卷")
    public ApiResponse<Boolean> updateVote(@RequestBody UpdateVoteReq req) {
        return ApiResponse.ok(voteService.updateVote(req,getCurrentAdminUserId()));
    }
    @PostMapping(value = "/votePage")
    @Operation(summary = "问卷列表")
    public ApiResponse<IPage<VotePageResp>> votePage(@RequestBody VotePageReq req) {
        return ApiResponse.ok(voteService.votePage(req));
    }
    @PostMapping(value = "/voteDetail")
    @Operation(summary = "问卷详情")
    public ApiResponse<VoteDetailResp> voteDetail(@RequestBody VoteDetailReq req) {
        return ApiResponse.ok(voteService.voteDetail(req));
    }
    @PostMapping(value = "/batchDeleteVote")
    @Operation(summary = "批量删除问卷")
    public ApiResponse<Boolean> batchDeleteVote(@RequestBody BatchDeleteVote req) {
        return ApiResponse.ok(voteService.batchDeleteVote(req, getCurrentAdminUserId()));
    }
    @PostMapping(value = "/copyVote")
    @Operation(summary = "复制问卷")
    public ApiResponse<Boolean> copyVote(@RequestBody CopyVoteReq req) {
        return ApiResponse.ok(voteService.copyVote(req, getCurrentAdminUserId()));
    }
    @PostMapping(value = "/updateVoteStatus")
    @Operation(summary = "修改投票状态")
    public ApiResponse<Boolean> updateVoteStatus(@RequestBody UpdateVoteStatusReq req) {
        return ApiResponse.ok(voteService.updateVoteStatus(req, getCurrentAdminUserId()));
    }
    @PostMapping(value = "/checkVoteAnswerData")
    @Operation(summary = "问卷答卷数据")
    public ApiResponse<IPage<CheckVoteAnswerDataResp>> checkVoteAnswerData(@RequestBody CheckVoteAnswerDataReq req) {
        return ApiResponse.ok(voteService.checkVoteAnswerData(req));
    }
    @PostMapping(value = "/exportCheckVoteAnswerData")
    @Operation(summary = "下载问卷答卷数据")
    public void exportCheckVoteAnswerData(@RequestBody CheckVoteAnswerDataReq req, HttpServletResponse response) throws Exception {
        ExcelUtil.exportNotColumn(response, "下载答卷成绩", voteService.getDataToExport(req));
    }
    @PostMapping(value = "/checkVoteQuestionData")
    @Operation(summary = "查看问卷问题详情")
    public ApiResponse<IPage<CheckVoteQuestionDataResp>> checkVoteQuestionData(@RequestBody CheckVoteQuestionDataReq req)  {
        return ApiResponse.ok(voteService.checkVoteQuestionData(req));
    }
    @PostMapping(value = "/voteTitleStatistics")
    @Operation(summary = "问卷题目统计")
    public ApiResponse<VoteTitleStatisticsResp> voteTitleStatistics(@RequestBody VoteTitleStatisticsReq req)  {
        return ApiResponse.ok(voteService.voteTitleStatistics(req));
    }
    @PostMapping(value = "/setVoteTime")
    @Operation(summary = "编辑问卷时间")
    public ApiResponse<Boolean> setVoteTime(@RequestBody SetVoteTimeReq req)  {
        return ApiResponse.ok(voteService.setVoteTime(req, getCurrentAdminUserId()));
    }
    @PostMapping(value = "/timedUpdateVoteStatus")
    @Operation(summary = "定时修改问卷状态（已发布（收集中））")
    public ApiResponse<Boolean> timedUpdateVoteStatus(@RequestBody BaseRequest req) {
        return ApiResponse.ok(voteService.timedUpdateVoteStatus(req));
    }
    @PostMapping(value = "/getPosterUrl")
    @Operation(summary = "获取海报配图")
    public ApiResponse<GetPosterUrlResp> getPosterUrl(@RequestBody GetPosterUrlReq req) {
        return ApiResponse.ok(voteService.getPosterUrl(req));
    }

    @PostMapping(value = "/getCustomerVoteInfo")
    @Operation(summary = "获取客户问卷信息")
    public ApiResponse<GetCustomerVoteInfoResp> getCustomerVoteInfo(@RequestBody CodeRequest req) {
        return ApiResponse.ok(voteService.getCustomerVoteInfo(req.getCode()));
    }
}
