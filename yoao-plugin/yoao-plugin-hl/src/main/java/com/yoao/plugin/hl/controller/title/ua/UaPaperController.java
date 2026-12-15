package com.yoao.plugin.hl.controller.title.ua;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.MobileAuthMode;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.web.BaseController;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.plugin.hl.dto.title.req.*;
import com.yoao.plugin.hl.service.title.PaperService;
import com.yoao.plugin.hl.service.title.TitleService;
import com.yoao.plugin.hl.vo.title.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;


/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-26 14:50
 **/
@RestController
@RequestMapping("/api/ua/paper")
@AuthSystem
@Tag(name = "uaPaper", description = "移动端-试卷管理")
public class UaPaperController extends BaseController {
    @Autowired
    private PaperService paperService;
    @Autowired
    private TitleService titleService;

    @PostMapping(value = "/beginAnswer")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "开始答题")
    public ApiResponse<GetPaperSetInfoResp> beginAnswer(@RequestBody BeginAnswerReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(paperService.beginAnswer(req));
    }

    @GetMapping(value = "/getBeginAnswerNewInfo")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "开始答题前获取最新版本信息")
    public ApiResponse<GetBeginAnswerNewResp> getBeginAnswerNew(BeginAnswerReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(paperService.getBeginAnswerNew(req));
    }

    @PostMapping(value = "/submitCustomerPaper")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "提交客户试卷")
    public ApiResponse<SubmitCustomerPaperResp> submitCustomerPaper(@RequestBody SubmitCustomerPaperReq req){
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(paperService.submitCustomerPaper(req,this.getCurrentUserId()));
    }
    @PostMapping(value = "/answerPaperTitleAnalysis")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "答题解析")
    public ApiResponse<AnswerPaperTitleAnalysisResp> answerPaperTitleAnalysis(@RequestBody AnswerPaperTitleAnalysisReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(paperService.answerPaperTitleAnalysis(req, this.getCurrentUserId()));
    }
    @PostMapping(value = "/deletePaperTestRecord")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "删除试卷测试记录")
    public ApiResponse<Boolean> deletePaperTestRecord(@RequestBody CodeRequest codeEntity) {
        return ApiResponse.ok(paperService.deletePaperTestRecord(codeEntity, this.getCurrentUserId()));
    }
    @PostMapping(value = "/testRecord")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "测试记录", description = "答题记录-测试问卷")
    public ApiResponse<List<TestRecordResp>> testRecord(@RequestBody TestRecordReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(paperService.testRecord(req));
    }
    @PostMapping(value = "/addTestPaperList")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "添加作业列表——试卷")
    public ApiResponse<List<AddTestPaperListResp>> addTestPaperList(@RequestBody AddTestPaperListReq req) {
        return ApiResponse.ok(paperService.addTestPaperList(req));
    }
    @PostMapping(value = "/testOfflineLessonDtl")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "课中作业详情")
    public ApiResponse<TestOfflineLessonDtlResp> testOfflineLessonDtl(@RequestBody TestOfflineLessonDtlReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(paperService.testOfflineLessonDtl(req));
    }
    @PostMapping(value = "/addTestList")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "批量添加作业列表")
    public ApiResponse<Boolean> addTestList(@RequestBody AddTestListReq req) {
        return ApiResponse.ok(paperService.addTestList(req, this.getCurrentUserId()));
    }
    @PostMapping(value = "/checkIsAnswer")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "校验是否已答", description = "开始答题前进行调用")
    public ApiResponse<CheckIsAnswerResp> checkIsAnswer(@RequestBody CheckIsAnswerReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(paperService.checkIsAnswer(req));
    }
    @PostMapping(value = "/submitTestCondition")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "作业提交情况")
    public ApiResponse<SubmitTestConditionResp> submitTestCondition(@RequestBody SubmitTestConditionReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(paperService.submitTestCondition(req));
    }
    @PostMapping(value = "/tableCornerMarkingNumber")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "工作台角标数字")
    public ApiResponse<Map<String,Integer>> tableCornerMarkingNumber(@RequestBody TestOfflineLessonDtlReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(paperService.tableCornerMarkingNumber(req));
    }
    @PostMapping(value = "/paperExplain")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "获取答题说明")
    public ApiResponse<String> paperExplain(@RequestBody CodeRequest req) {
        return ApiResponse.ok(paperService.paperExplain(req));
    }
    @PostMapping(value = "/testPaperTitleStatistics")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "作业试卷题目统计")
    public ApiResponse<List<TestPaperTitleStatisticsResp>> testPaperTitleStatistics(@RequestBody TestPaperTitleStatisticsReq req) {
        return ApiResponse.ok(paperService.testPaperTitleStatistics(req));
    }

    @PostMapping(value = "/inTheCoursePush")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "课中作业推送")
    public ApiResponse<Boolean> inTheCoursePush(@RequestBody InTheCoursePushReq req) {
        if(StringUtils.isEmpty(req.getLiveOrLessonCode()))
            return ApiResponse.fail("课中作业课期编码不能为空");

        if(StringUtils.isEmpty(req.getVersionCode()))
            return ApiResponse.fail("试卷版本编码不能为空");

        return ApiResponse.ok(paperService.inTheCoursePush(req, this.getCurrentUserId()));
    }

    @PostMapping(value = "/problemTrackingPush")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "问题跟踪推送")
    public ApiResponse<Boolean> problemTrackingPush(@RequestBody ProblemTrackingPushReq req) {
        return ApiResponse.ok(paperService.problemTrackingPush(req));
    }
    @PostMapping(value = "/pushLaterTest")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "推送后的课中作业")
    public ApiResponse<List<PushLaterTestResp>> pushLaterTest(@RequestBody PushLaterTestReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(paperService.pushLaterTest(req));
    }
    @PostMapping(value = "/pushLaterTestV2")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "推送后的课中作业--优化版")
    public ApiResponse<List<PushLaterTestResp>> pushLaterTestV2(@RequestBody PushLaterTestReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(paperService.pushLaterTestV2(req));
    }
    @PostMapping(value = "/customerTest")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "学员课程作业")
    public ApiResponse<List<CustomerTestResp>> customerTest(@RequestBody CustomerTestReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(paperService.customerTest(req));
    }
    @PostMapping(value = "/personalRankingList")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "个人排行榜")
    public ApiResponse<List<PersonalRankingListResp>> personalRankingList(@RequestBody PersonalRankingListReq req) {
        return ApiResponse.ok(paperService.personalRankingList(req));
    }
    @PostMapping(value = "/groupRankingList")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "小组排行榜")
    public ApiResponse<List<GroupRankingListResp>> groupRankingList(@RequestBody PersonalRankingListReq req) {
        return ApiResponse.ok(paperService.groupRankingList(req));
    }
    @PostMapping(value = "/checkCustomerAnswered")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "查看客户已答试卷、问卷、调研问卷")
    public ApiResponse<List<CheckCustomerAnsweredResp>> checkCustomerAnswered(@RequestBody CheckCustomerAnsweredReq req) {
        return ApiResponse.ok(paperService.checkCustomerAnswered(req));
    }
    @PostMapping(value = "/rankingTab")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "排行榜题头")
    public ApiResponse<RankingTabResp> rankingTab(@RequestBody RankingTabReq req) {
        return ApiResponse.ok(paperService.rankingTab(req));
    }
    @PostMapping(value = "/recommendStudyDtl")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "推荐学习详情")
    public ApiResponse<RecommendStudyDtlResp> recommendStudyDtl(@RequestBody RecommendStudyDtlReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(paperService.recommendStudyDtl(req));
    }
    @PostMapping(value = "/commentAction")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "点评")
    public ApiResponse<Boolean> commentAction(@RequestBody CommentActionReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(paperService.commentAction(req, this.getCurrentUserId()));
    }
    @PostMapping(value = "/testCommentList")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "作业点评列表")
    public ApiResponse<List<TestCommentListResp>> testCommentList(@RequestBody TestCommentListReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(paperService.testCommentList(req));
    }
    @PostMapping(value = "/customerTestRecommendList")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "学员作业点评列表")
    public ApiResponse<List<CustomerTestRecommendListResp>> customerTestRecommendList(@RequestBody CustomerTestRecommendListReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(paperService.customerTestRecommendList(req));
    }
    @PostMapping(value = "/downloadTitleTemplateUrl")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @Operation(summary = "下载答题模板地址")
    public void downloadTemplateUrl(@RequestBody CodeRequest req, HttpServletResponse response) {
        titleService.downloadTitleTemplateUrl(req.getCode(),response);
    }
    @PostMapping(value = "/checkIsHaveRecommendStudy")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "校验是否有推荐学习", description = "传版本号")
    public ApiResponse<List<CheckIsHaveRecommendStudyResp>> checkIsHaveRecommendStudy(@RequestBody CodeRequest req) {
        return ApiResponse.ok(paperService.checkIsHaveRecommendStudy(req.getCode(),null));
    }
    @PostMapping(value = "/getCustomerTestUserLecturer")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "获取客户作业--讲师")
    public ApiResponse<GetCustomerTestUserLecturerResp> getCustomerTestUserLecturer(@RequestBody GetCustomerTestUserLecturerReq req) {
        return ApiResponse.ok(paperService.getCustomerTestUserLecturer(req));
    }
    @PostMapping(value = "/setExcellent")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "设置优秀作业")
    public ApiResponse<Boolean> setExcellent(@RequestBody SetExcellentReq req) {
        return ApiResponse.ok(paperService.setExcellent(req, this.getCurrentUserId()));
    }
    @PostMapping(value = "/excellentTestList")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "优秀作业列表页")
    public ApiResponse<ExcellentTestListResp> excellentTestList(@RequestBody ExcellentTestListReq req) {
        return ApiResponse.ok(paperService.excellentTestList(req));
    }
    @PostMapping(value = "/pushMessage")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "不会做")
    public ApiResponse<Boolean> pushMessage(@RequestBody PushMessageReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(paperService.pushMessage(req, this.getCurrentUserId()));
    }
    @PostMapping(value = "/getCustomerNoDoTestPage")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "获取登录人未答作业列表")
    public ApiResponse<List<GetCustomerNoDoTestPageResp>> getCustomerNoDoTestPage(@RequestBody GetCustomerNoDoTestPageReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(paperService.getCustomerNoDoTestPage(req));
    }

    @PostMapping(value = "/uaPaperOrVoteList")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "移动端-试卷/调研问卷列表")
    public ApiResponse<IPage<UaPaperOrVoteListResp>> uaPaperOrVoteList(@RequestBody UaPaperOrVoteListReq req) {
        return ApiResponse.ok(paperService.uaPaperOrVoteList(req));
    }

    @PostMapping(value = "/paperTestCount")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "试卷测评次数")
    public ApiResponse<Integer> paperTestCount(@RequestBody BaseRequest req) {
        return ApiResponse.ok(paperService.paperTestCount(this.getCurrentCustomerCode()));
    }

    @PostMapping(value = "/uaMyEvaluationList")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "移动端-我的测评列表")
    public ApiResponse<IPage<UaMyEvaluationResp>> uaMyEvaluationList(@RequestBody UaMyEvaluationReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        return ApiResponse.ok(paperService.uaMyEvaluationList(req));
    }

    @PostMapping(value = "/uaSubjectStatistics")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "移动端-学科测评统计", description = "统计学科下所有已提交的答题人次与平均分")
    public ApiResponse<UaSubjectStatisticsResp> uaSubjectStatistics(@RequestBody UaSubjectStatisticsReq req) {
        return ApiResponse.ok(paperService.uaSubjectStatistics(req));
    }

    @PostMapping(value = "/uaEvaluationTopList")
    @AuthSystem(modes = MobileAuthMode.TOKEN, system = AuthSystemType.MOBILE)
    @Operation(summary = "移动端-测评top（学科）", description = "仅返回存在已发布试卷的归属学科")
    public ApiResponse<List<UaEvaluationTopResp>> uaEvaluationTopList(@RequestBody BaseRequest req) {
        return ApiResponse.ok(paperService.uaEvaluationTopList());
    }
}
