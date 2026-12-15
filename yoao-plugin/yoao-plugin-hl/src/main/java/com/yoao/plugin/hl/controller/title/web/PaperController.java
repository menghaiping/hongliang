package com.yoao.plugin.hl.controller.title.web;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.common.CodeListRequest;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.entity.BaseEntity;
import com.yoao.boot.excel.util.ExcelUtil;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.title.req.*;
import com.yoao.plugin.hl.service.title.PaperService;
import com.yoao.plugin.hl.vo.title.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author tdd
 * @since 2023-12-19
 */
@RestController
@RequestMapping("/api/paper")
@AuthSystem
@Tag(name = "paper", description = "试卷管理")
public class PaperController extends BaseController{
    @Autowired
    private PaperService paperService;

    @PostMapping(value = "/relevancePaperPage")
    @Operation(summary = "关联试卷列表")
    public ApiResponse<IPage<RelevancePaperPageResp>> relevancePaperPage(@RequestBody RelevancePaperPageReq req) {
        return ApiResponse.ok(paperService.relevancePaperPage(req));
    }
    @PostMapping(value = "/setPaper")
    @Operation(summary = "设置试卷")
    public ApiResponse<Boolean> setPaper(@RequestBody SetPaperReq req) {
        return ApiResponse.ok(paperService.setPaper(req, getCurrentUserId()));
    }
    @PostMapping(value = "/paperPage")
    @Operation(summary = "试卷列表")
    public ApiResponse<IPage<PaperPageResp>> paperPage(@RequestBody PaperPageReq req) {
        return ApiResponse.ok(paperService.paperPage(req));
    }
    @PostMapping(value = "/getPaperDetail")
    @Operation(summary = "试卷详情")
    public ApiResponse<GetPaperDetailResp> getPaperDetail(@RequestBody GetPaperDetailReq req) {
        return ApiResponse.ok(paperService.getPaperDetail(req));
    }
    @PostMapping(value = "/batchDeletePaper")
    @Operation(summary = "批量删除试卷")
    public ApiResponse<Boolean> batchDeletePaper(@RequestBody BatchDeletePaperReq req) {
        return ApiResponse.ok(paperService.batchDeletePaper(req, getCurrentUserId()));
    }
    @PostMapping(value = "/batchChoiceTitle")
    @Operation(summary = "选择题目---批量添加")
    public ApiResponse<List<TitleInfoResp>> batchChoiceTitle(@RequestBody BatchChoiceTitleReq req) {
        return ApiResponse.ok(paperService.batchChoiceTitle(req));
    }
    @PostMapping(value = "/smartChoiceTitle")
    @Operation(summary = "选择题目---智能选题")
    public ApiResponse<List<TitleInfoResp>> smartChoiceTitle(@RequestBody SmartChoiceTitle req) {
        return ApiResponse.ok(paperService.smartChoiceTitle(req));
    }
    @PostMapping(value = "/smartChoiceTitleShowTitleNum")
    @Operation(summary = "选择题目---智能选题展示题目数量")
    public ApiResponse<Integer> smartChoiceTitleShowTitleNum(@RequestBody SmartChoiceTitleShowTitleNum req) {
        return ApiResponse.ok(paperService.smartChoiceTitleShowTitleNum(req));
    }
    @PostMapping(value = "/choiceTitle")
    @Operation(summary = "选择题目---手动选题")
    public ApiResponse<List<TitleInfoResp>> manualChoiceTitle(@RequestBody ManualChoiceTitleReq req) {
        return ApiResponse.ok(paperService.manualChoiceTitle(req));
    }
    @PostMapping(value = "/setTitleScore")
    @Operation(summary = "设置题目分值")
    public ApiResponse<Boolean> setTitleScore(@RequestBody SetTitleScoreReq req) {
        return ApiResponse.ok(paperService.setTitleScore(req, getCurrentUserId()));
    }
    @PostMapping(value = "/moveTitle")
    @Operation(summary = "移动题目")
    public ApiResponse<Boolean> moveTitle(@RequestBody MoveTitleReq req) {
        return ApiResponse.ok(paperService.moveTitle(req, getCurrentUserId()));
    }
    @PostMapping(value = "/deleteChoiceTitle")
    @Operation(summary = "选择题目---删除题目")
    public ApiResponse<Boolean> deleteChoiceTitle(@RequestBody DeleteChoiceTitleReq req) {
        return ApiResponse.ok(paperService.deleteChoiceTitle(req, getCurrentUserId()));
    }
    @PostMapping(value = "/updatePaperStatus")
    @Operation(summary = "修改试卷状态")
    public ApiResponse<Boolean> updatePaperStatus(@RequestBody UpdatePaperStatusReq req) {
        return ApiResponse.ok(paperService.updatePaperStatus(req, getCurrentUserId()));
    }
    @PostMapping(value = "/checkAnswerGrade")
    @Operation(summary = "查看答卷成绩")
    public ApiResponse<IPage<CheckAnswerGradeResp>> checkAnswerGrade(@RequestBody CheckAnswerGradeReq req) {
        return ApiResponse.ok(paperService.checkAnswerGrade(req));
    }
    @PostMapping(value = "/deleteAnswerGrade")
    @Operation(summary = "删除答题成绩")
    public ApiResponse<Boolean> deleteAnswerGrade(@RequestBody DeleteAnswerGrade req) {
        return ApiResponse.ok(paperService.deleteAnswerGrade(req, getCurrentUserId()));
    }
    @PostMapping(value = "/answerPaperDetail")
    @Operation(summary = "答卷详情")
    public ApiResponse<AnswerPaperDetailResp> answerPaperDetail(@RequestBody AnswerPaperDetailReq req) {
        return ApiResponse.ok(paperService.answerPaperDetail(req));
    }
    @PostMapping(value = "/titleStatistics")
    @Operation(summary = "题目统计")
    public ApiResponse<TitleStatisticsResp> titleStatistics(@RequestBody TitleStatisticsReq req) {
        return ApiResponse.ok(paperService.titleStatistics(req));
    }
    @PostMapping(value = "/copyPaper")
    @Operation(summary = "复制试卷")
    public ApiResponse<Boolean> copyPaper(@RequestBody CopyPaperReq req) {
        return ApiResponse.ok(paperService.copyPaper(req, getCurrentUserId()));
    }
    @PostMapping(value = "/updatePaper")
    @Operation(summary = "修改试卷")
    public ApiResponse<Boolean> updatePaper(@RequestBody UpdatePaperReq req) {
        return ApiResponse.ok(paperService.updatePaper(req, getCurrentUserId()));
    }
    @PostMapping(value = "/generatePaperTwoDimensionCode")
    @Operation(summary = "生成试卷二维码")
    public ApiResponse<String> generatePaperTwoDimensionCode(@RequestBody GeneratePaperTwoDimensionCode req) {
        return ApiResponse.ok(paperService.generatePaperTwoDimensionCode(req));
    }
    @PostMapping(value = "/exportAnswerGrade")
    @Operation(summary = "下载答卷成绩")
    public void exportAnswerGrade(@RequestBody CheckAnswerGradeReq req, HttpServletResponse response) throws Exception {
        List<ExportAnswerGradeResp> exportAnswerGradeResp = paperService.exportAnswerGrade(req);
        ExcelUtil.exportFun(response, "下载答卷成绩", ExportAnswerGradeResp.class, exportAnswerGradeResp);
    }
    @PostMapping(value = "/getPaperCodesByPaperName")
    @Operation(summary = "根据试卷名称模糊查询试卷code列表--内网调用")
    public ApiResponse<List<String>> getPaperCodesByPaperName(@RequestBody CodeRequest req) {
        return ApiResponse.ok(paperService.getPaperCodesByPaperName(req));
    }
    @PostMapping(value = "/getPaperVersionsCodesByPaperName")
    @Operation(summary = "根据试卷名称模糊查询试卷版本code列表--内网调用")
    public ApiResponse<List<String>> getPaperVersionsCodesByPaperName(@RequestBody CodeRequest req) {
        return ApiResponse.ok(paperService.getPaperVersionsCodesByPaperName(req));
    }
    @PostMapping(value = "/getPaperInfoByPaperVersions")
    @Operation(summary = "根据试卷版本编码获取此版本试卷的基本信息--内网调用")
    public ApiResponse<List<GetPaperInfoByPaperVersionsResp>> getPaperInfoByPaperVersions(@RequestBody CodeListRequest req) {
        return ApiResponse.ok(paperService.getPaperInfoByPaperVersions(req));
    }
    @PostMapping(value = "/addTitleBlankRelevanceInfo")
    @Operation(summary = "添加关联信息--内网调用")
    public ApiResponse<Boolean> addTitleBlankRelevanceInfo(@RequestBody AddTitleBlankRelevanceInfoReq req) {
        return ApiResponse.ok(paperService.addTitleBlankRelevanceInfo(req));
    }

    /**
     * @description:问卷邀请填写分享
     * @param req
     * @return Boolean>
     * @author liufei
     * @date 2024/9/23 15:08
     **/
    @PostMapping(value = "paperShareInfo")
    public ApiResponse<QuestionBankShareResp> paperShareInfo(@RequestBody CodeRequest req){
        return ApiResponse.ok(paperService.paperShareInfo(req.getCode()));
    }

    /**
     * @description:课中作业分享
     * @param req
     * @return Boolean>
     * @author liufei
     * @date 2024/9/23 15:08
     **/
    @PostMapping(value = "InTheCourseShareInfo")
    public ApiResponse<QuestionBankShareResp> InTheCourseShareInfo(@RequestBody QuestionBankShareReq req){
        return ApiResponse.ok(paperService.InTheCourseShareInfo(req));
    }

    @PostMapping(value = "/testDtlByOfflineCode")
    @Operation(summary = "根据线下课程编码获取课中作业")
    public ApiResponse<List<TestDtlByOfflineCodeResp>> testDtlByOfflineCode(@RequestBody CodeRequest req){
        return ApiResponse.ok(paperService.testDtlByOfflineCode(req));
    }
    @PostMapping(value = "/updateOfflineInTest")
    @Operation(summary = "更新线下课程的课中作业")
    public ApiResponse<Boolean> updateOfflineInTest(@RequestBody UpdateOfflineInTestReq req){
        return ApiResponse.ok(paperService.updateOfflineInTest(req, getCurrentUserId()));
    }
    @PostMapping(value = "/testNumByOfflineCourseCodes")
    @Operation(summary = "根据课程编码获取课中作业数量")
    public ApiResponse<Map<String,Integer>> testNumByOfflineCourseCodes(@RequestBody CodeListRequest req){
        return ApiResponse.ok(paperService.testNumByOfflineCourseCodes(req));
    }
    @PostMapping(value = "/pushTestByLessonCode")
    @Operation(summary = "根据课期查已推送的课中作业", description = "传课期编码")
    public ApiResponse<List<String>> pushTestByLessonCode(@RequestBody CodeRequest codeEntity) {
        return ApiResponse.ok(paperService.pushTestByLessonCode(codeEntity));
    }
    @PostMapping(value = "/pushTestByLessonCodeList")
    @Operation(summary = "根据课期查已推送的课中作业--批量查", description = "传课期编码")
    public ApiResponse<List<PushTestByLessonCodeListResp>> pushTestByLessonCodeList(@RequestBody CodeListRequest codeListEntity) {
        return ApiResponse.ok(paperService.pushTestByLessonCodeList(codeListEntity.getCodes()));
    }
    @PostMapping(value = "/getPaperCustomerCode")
    @Operation(summary = "获取客户回答试卷编码")
    public ApiResponse<String> getPaperCustomerCode(@RequestBody GetPaperCustomerCodeReq req) {
        return ApiResponse.ok(paperService.getPaperCustomerCode(req));
    }
    @PostMapping(value = "/backgroundPush")
    @Operation(summary = "后台推送")
    public ApiResponse<Boolean> backgroundPush(@RequestBody BackgroundPushReq req) {
        req.setCustomerCode(this.getCurrentCustomerCode());
        req.setPushEmployeeCode(this.getCurrentAdminUser().getAccount());
        return ApiResponse.ok(paperService.backgroundPush(req, getCurrentUserId()));
    }
    @PostMapping(value = "/backgroundPushDtlPage")
    @Operation(summary = "后台推送详情列表")
    public ApiResponse<IPage<BackgroundPushDtlPageResp>> backgroundPushDtlPage(@RequestBody BackgroundPushDtlPageReq req) {
        return ApiResponse.ok(paperService.backgroundPushDtlPage(req));
    }
    @PostMapping(value = "/downloadPushDtlUrl")
    @Operation(summary = "下载推送详情地址", description = "传下载地址url")
    public void downloadTemplateUrl(@RequestBody CodeRequest req, HttpServletResponse response) {
        paperService.downloadPushDtlUrl(req.getCode(),response);
    }
    @PostMapping(value = "/downloadEmployeeCodeUrl")
    @Operation(summary = "下载导入员工工号模版")
    public void downloadEmployeeCodeUrl(@RequestBody BaseRequest req, HttpServletResponse response) {
        paperService.downloadEmployeeCodeUrl(response);
    }
    @PostMapping(value = "/downloadCustomerUserIdUrl")
    @Operation(summary = "下载导入客户ID模版")
    public void downloadCustomerUserIdUrl(@RequestBody BaseRequest req, HttpServletResponse response) {
        paperService.downloadCustomerUserIdUrl(response);
    }
    @Operation(summary = "下载客户答案数据（固定模版）")
    @PostMapping(value = "/exportCustomerPaperFixedTemplate")
    public void exportCustomerPaperFixedTemplate(@RequestBody ExportCustomerPaperFixedTemplateReq req, HttpServletResponse response){
        paperService.exportCustomerPaperFixedTemplate(req,response);
    }
    //@AuthSystem(login = false,sign = false,timestamp = false)
    @Operation(summary = "下载Excel导入题目模版")
    @PostMapping(value = "/exportTitleImportTemplate")
    public void exportTitleImportTemplate(@RequestBody BaseRequest req, HttpServletResponse response){
        paperService.exportTitleImportTemplate(response);
    }
    @Operation(summary = "更新归属人编码")
    @PostMapping(value="/updateBelongEmployeeCodeV2")
    public ApiResponse<Boolean> updateBelongEmployeeCodeV2(@RequestBody CodeRequest req) {
        return ApiResponse.ok(paperService.updateBelongEmployeeCodeV2(req));
    }
    @AuthSystem(sign = false, timestamp = false)
    @PostMapping(value = "/excelImportTitle")
    @Operation(summary = "选择题目---excel导入")
    public ApiResponse<List<TitleInfoResp>>excelImportTitle(@RequestParam(value = "file") MultipartFile file) throws IOException {
        // 模板只有第一个 sheet，表头占第 1 行，从第 2 行开始读
        List<ExcelImportTitleReq> data = ExcelUtil.importFun(file.getInputStream(), 0, 1, ExcelImportTitleReq.class);
        return ApiResponse.ok(paperService.excelImportTitle(data));
    }
    @PostMapping(value = "/batchUpdatePaperBelongGroup")
    @Operation(summary = "批量修改试卷分组")
    public ApiResponse<Boolean> batchUpdatePaperBelongGroup(@RequestBody BatchUpdatePaperBelongGroupReq req) {
        return ApiResponse.ok(paperService.batchUpdatePaperBelongGroup(req, getCurrentUserId()));
    }
    @PostMapping(value = "/batchActionPaperTag")
    @Operation(summary = "批量处理试卷标签")
    public ApiResponse<Boolean>batchActionPaperTag(@RequestBody BatchActionPaperTagReq req) {
        return ApiResponse.ok(paperService.batchActionPaperTag(req, getCurrentUserId()));
    }
}
