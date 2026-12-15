package com.yoao.plugin.hl.controller.title.web;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.entity.BaseEntity;
import com.yoao.boot.excel.util.ExcelUtil;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.title.req.*;
import com.yoao.plugin.hl.service.title.TitleService;
import com.yoao.plugin.hl.vo.title.BatchImportAddTitleResp;
import com.yoao.plugin.hl.vo.title.CheckTitleInfoResp;
import com.yoao.plugin.hl.vo.title.ExcelData;
import com.yoao.plugin.hl.vo.title.TitlePageResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author tdd
 * @since 2023-12-19
 */
@RestController
@RequestMapping("/api/title")
@AuthSystem
@Tag(name = "title", description = "题目管理")
public class TitleController extends BaseController {

    @Autowired
    private TitleService titleService;

    @PostMapping(value = "/titlePage")
    @Operation(summary = "题目列表")
    public ApiResponse<IPage<TitlePageResp>> titlePage(@RequestBody TitlePageReq req) {
        return ApiResponse.ok(titleService.titlePage(req));
    }
    @PostMapping(value = "/addTitle")
    @Operation(summary = "批量添加试题")
    public ApiResponse<Boolean> batchAddTitle(@RequestBody BatchAddTitleReq req) {
        return ApiResponse.ok(titleService.batchAddTitle(req,getCurrentAdminUserId()));
    }
    @PostMapping(value = "/updateTitle")
    @Operation(summary = "修改试题")
    public ApiResponse<Boolean>updateTitle(@RequestBody UpdateTitleReq req) {
        return ApiResponse.ok(titleService.updateTitle(req,getCurrentAdminUserId()));
    }
    @PostMapping(value = "/batchDeleteTitle")
    @Operation(summary = "批量删除试题")
    public ApiResponse<Boolean>batchDeleteTitle(@RequestBody BatchDeleteTitleReq req) {
        return ApiResponse.ok(titleService.batchDeleteTitle(req,getCurrentAdminUserId()));
    }
    @PostMapping(value = "/batchSynchronousUpdateTitle")
    @Operation(summary = "批量同步更新设试题--问卷、试卷")
    public ApiResponse<Boolean>batchSynchronousUpdateTitle(@RequestBody BatchSynchronousUpdateTitleReq req) {
        return ApiResponse.ok(titleService.batchSynchronousUpdateTitle(req,getCurrentAdminUserId()));
    }
    @PostMapping(value = "/batchSynchronousUpdateTitleToSurveyVote")
    @Operation(summary = "批量同步更新设试题--调研问卷")
    public ApiResponse<Boolean>batchSynchronousUpdateTitleToSurveyVote(@RequestBody BatchSynchronousUpdateTitleReq req) {
        return ApiResponse.ok(titleService.batchSynchronousUpdateTitleToSurveyVote(req,getCurrentAdminUserId()));
    }
    @PostMapping(value = "/checkTitleInfo")
    @Operation(summary = "查看试题")
    public ApiResponse<CheckTitleInfoResp>checkTitleInfo(@RequestBody CheckTitleInfoReq req) {
        return ApiResponse.ok(titleService.checkTitleInfo(req));
    }
    @PostMapping(value = "/batchActionTag")
    @Operation(summary = "批量处理标签")
    public ApiResponse<Boolean>batchActionTag(@RequestBody BatchActionTagReq req) {
        return ApiResponse.ok(titleService.batchActionTag(req,getCurrentAdminUserId()));
    }
    @PostMapping(value = "/downloadTemplateUrl")
    @Operation(summary = "下载批量导入模板地址")
    public void downloadTemplateUrl(@RequestBody BaseRequest req, HttpServletResponse response) {
        titleService.downloadTemplateUrl(req,response);
    }
    @AuthSystem(sign = false, timestamp = false)
    @PostMapping(value = "/batchImportAddTitle")
    @Operation(summary = "批量导入新增题目")
    public ApiResponse<BatchImportAddTitleResp>batchImportAddTitle(@RequestParam(value = "file") MultipartFile file) throws IOException {
        // 数据在第一个 sheet（题目模板），从第 2 行开始读，第 6 列（F）起为选项
        List<BatchImportAddTitleReq> data = ExcelUtil.readExcelToOptionsList(file.getInputStream(), 0, 1, BatchImportAddTitleReq.class, 5);
        return ApiResponse.ok(titleService.batchImportAddTitle(data));
    }
    @PostMapping(value = "/batchImportAddTitleDocx")
    @AuthSystem(sign = false, timestamp = false)
    @Operation(summary = "批量导入新增题目(文档)")
    public ApiResponse<BatchImportAddTitleResp>batchImportAddTitleDocx(@RequestBody BatchImportAddTitleByDocx req){
        return ApiResponse.ok(titleService.batchImportAddTitleDocx(req));
    }
    @PostMapping(value = "/analysisExcel")
    @Operation(summary = "解析Excel")
    public ApiResponse<List<ExcelData>>analysisExcel(@RequestParam(value = "file") MultipartFile file) throws IOException {
        return ApiResponse.ok(titleService.analysisExcel(file));
    }
    @PostMapping(value = "/downloadTemplateExchangeFillUrl")
    @Operation(summary = "下载批量导入交换填空题模板地址")
    public void downloadTemplateExchangeFillUrl(@RequestBody BaseRequest req, HttpServletResponse response) {
        titleService.downloadTemplateExchangeFillUrl(req,response);
    }
    @PostMapping(value = "/batchImportExchangeTitle")
    @AuthSystem(sign = false, timestamp = false)
    @Operation(summary = "批量导入新增交换填空题目")
    public ApiResponse<BatchImportAddTitleResp>batchImportExchangeTitle(@RequestParam(value = "file") MultipartFile file) throws IOException {
        List<BatchImportExchangeTitleReq> data = ExcelUtil.importFun(file.getInputStream(), BatchImportExchangeTitleReq.class);
        return ApiResponse.ok(titleService.batchImportExchangeTitle(data));
    }
    @PostMapping(value = "/batchUpdateTitleBelongGroup")
    @Operation(summary = "批量修改题目分组")
    public ApiResponse<Boolean>batchUpdateTitleBelongGroup(@RequestBody BatchUpdateTitleBelongGroupReq req) {
        return ApiResponse.ok(titleService.batchUpdateTitleBelongGroup(req,getCurrentAdminUserId()));
    }
    @PostMapping(value = "/exportTitlePage")
    @Operation(summary = "导出题目列表")
    public void exportTitlePage(@RequestBody TitlePageReq req, HttpServletResponse response) throws Exception {
        ExcelUtil.exportNotColumn(response, "题目列表", titleService.exportTitlePage(req));
    }

    @PostMapping(value = "/batchImportAddTitleWord")
    @AuthSystem(sign = false, timestamp = false,login = false)
    @Operation(summary = "批量导入新增题目(Word文档文件)")
    public ApiResponse<BatchImportAddTitleResp>batchImportAddTitleWord(@RequestParam(value = "file") MultipartFile file) throws IOException {
        return ApiResponse.ok(titleService.batchImportAddTitleWord(file));
    }
}
