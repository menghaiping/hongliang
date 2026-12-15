package com.yoao.plugin.hl.controller.title.ua;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.MobileAuthMode;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.title.req.*;
import com.yoao.plugin.hl.service.title.VoteService;
import com.yoao.plugin.hl.vo.title.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-24 17:25
 **/
@RestController
@RequestMapping("/api/ua/vote")
@AuthSystem
@Tag(name = "uaVote", description = "UaVOTE 移动端-问卷管理")
public class UaVoteController extends BaseController {
    @Autowired
    private VoteService voteService;
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "开始投票")
    @PostMapping(value = "/beginVote")
    public ApiResponse<BeginVoteResp> beginVote(@RequestBody BeginVoteReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(voteService.beginVote(req));
    }

    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "开始投票前获取最新版本信息")
    @GetMapping(value = "/getBeginVoteNewInfo")
    public ApiResponse<GetBeginVoteNewResp> getBeginVoteNewInfo(BeginVoteReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(voteService.getBeginVoteNewInfo(req));
    }

    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "提交投票结果")
    @PostMapping(value = "/submitVoteResult")
    public ApiResponse<SubmitVoteResultResp> submitVote(@RequestBody SubmitVoteResultReq req){
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(voteService.submitVote(req, this.getCurrentUserId()));
    }
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "投票记录")
    @PostMapping(value = "/voteRecord")
    public ApiResponse<List<VoteRecordResp>> submitVote(@RequestBody VoteRecordReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(voteService.voteRecord(req));
    }
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "查看投票纪录")
    @PostMapping(value = "/checkVoteRecord")
    public ApiResponse<CheckVoteRecordResp> checkVoteRecord(@RequestBody CheckVoteRecordReq req) {
        return ApiResponse.ok(voteService.checkVoteRecord(req,this.getCurrentCustomerCode()));
    }
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "删除问卷测试记录",description = "传paperCustomerCode")
    @PostMapping(value = "/deleteVoteTestRecord")
    public ApiResponse<Boolean> deleteVoteTestRecord(@RequestBody CodeRequest codeEntity) {
        return ApiResponse.ok(voteService.deleteVoteTestRecord(codeEntity,getCurrentUserId()));
    }
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "添加作业列表——问卷")
    @PostMapping(value = "/addTestVoteList")
    public ApiResponse<List<AddTestVoteListResp>> addTestVoteList(@RequestBody AddTestVoteListReq req) {
        return ApiResponse.ok(voteService.addTestVoteList(req));
    }
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "展示问卷详情")
    @PostMapping(value = "/showVoteDetail")
    public ApiResponse<VoteDetailResp> showVoteDetail(@RequestBody VoteDetailReq req) {
        return ApiResponse.ok(voteService.voteDetail(req));
    }
}
