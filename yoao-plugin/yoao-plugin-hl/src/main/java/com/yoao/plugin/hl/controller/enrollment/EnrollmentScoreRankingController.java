package com.yoao.plugin.hl.controller.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportResult;
import com.yoao.plugin.hl.dto.enrollment.GetScoreRankingPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentScoreRankingEntity;
import com.yoao.plugin.hl.service.enrollment.EnrollmentScoreRankingServiceImpl;
import com.yoao.plugin.hl.vo.enrollment.GetRankingBoardResp;
import com.yoao.plugin.hl.vo.enrollment.ScoreRankingResultResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.List;

/**
 * <p>
 * 一分一段排名查询 前端控制器
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@RestController
@RequestMapping("/api/enrollment/scoreRanking")
@Tag(name = "ENROLLMENT - 一分一段排名查询")
public class EnrollmentScoreRankingController extends BaseController {

    @Autowired
    private EnrollmentScoreRankingServiceImpl enrollmentScoreRankingService;

    @Operation(summary = "分页查询一分一段排名", description = "查询各专业的一分一段排名统计表")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getPage")
    public ApiResponse<IPage<EnrollmentScoreRankingEntity>> getPage(GetScoreRankingPageReq req) {
        return ApiResponse.ok(enrollmentScoreRankingService.getScoreRankingPage(req));
    }

    @Operation(summary = "查询考生分数排名", description = "查询考生分数在全省的排名情况及可报考的院校列表")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getRanking")
    public ApiResponse<ScoreRankingResultResp> getRanking(String majorCode, Integer year, Integer score) {
        return ApiResponse.ok(enrollmentScoreRankingService.getScoreRankingResult(majorCode, year, score));
    }

    @Operation(summary = "查询一分一段统计表", description = "查询指定专业的一分一段统计表，用于前端展示完整表格")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getRankingTable")
    public ApiResponse<List<EnrollmentScoreRankingEntity>> getRankingTable(String majorCode, Integer year) {
        return ApiResponse.ok(enrollmentScoreRankingService.getScoreRankingTable(majorCode, year));
    }

    @Operation(summary = "一分一段排名表（门户页面）", description = "按专业名 + 年度一次返回整页数据：年度下拉、同类别多专业名提示、"
            + "公办/民办/计划外三段的每档分数与累计人数（含计划数边界行）、以及每档「超此分可上」的院校及计划类型")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getRankingBoard")
    public ApiResponse<GetRankingBoardResp> getRankingBoard(String majorName, String majorCode, Integer year) {
        return ApiResponse.ok(enrollmentScoreRankingService.getRankingBoard(majorName, majorCode, year));
    }

    @Operation(summary = "查询专业名称列表", description = "根据专业名称模糊查询，用于前端自动补全")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getMajorNameList")
    public ApiResponse<List<String>> getMajorNameList(String majorName) {
        return ApiResponse.ok(enrollmentScoreRankingService.getMajorNameList(majorName));
    }

    @Operation(summary = "新增一分一段排名", description = "新增一条一分一段排名记录")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @PostMapping(value = "/add")
    public ApiResponse<Boolean> add(@RequestBody @Valid EnrollmentScoreRankingEntity entity) {
        entity.setCreateBy(this.getCurrentAdminUserId());
        return ApiResponse.ok(enrollmentScoreRankingService.save(entity));
    }

    @Operation(summary = "修改一分一段排名", description = "根据ID修改一分一段排名记录")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @PutMapping(value = "/update")
    public ApiResponse<Boolean> update(@RequestBody @Valid EnrollmentScoreRankingEntity entity) {
        entity.setUpdateBy(this.getCurrentAdminUserId());
        return ApiResponse.ok(enrollmentScoreRankingService.updateById(entity));
    }

    @Operation(summary = "删除一分一段排名", description = "根据ID删除一分一段排名记录（逻辑删除）")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @DeleteMapping(value = "/delete/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Long id) {
        return ApiResponse.ok(enrollmentScoreRankingService.removeById(id));
    }

    @Operation(summary = "下载一分一段导入模板",
            description = "withData=false 给空白模板（补录单条用）；true 给上一年度数据做底稿，改完直接导回")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/importTemplate")
    public void importTemplate(HttpServletResponse response,
                               @RequestParam(required = false) Integer year,
                               @RequestParam(required = false, defaultValue = "false") Boolean withData) {
        enrollmentScoreRankingService.writeImportTemplate(response, year, withData);
    }

    @Operation(summary = "导入一分一段",
            description = "上传按模板填写的 xlsx；按「本科专业代码 + 年度 + 分数」覆盖，可重复导入。skipInvalid=true 时跳过校验不通过的行")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE}, sign = false)
    @PostMapping(value = "/importExcel")
    public ApiResponse<EnrollmentImportResult> importExcel(@RequestParam(value = "file") MultipartFile file,
                                                           @RequestParam Integer year,
                                                           @RequestParam(required = false) Boolean skipInvalid) {
        return ApiResponse.ok(enrollmentScoreRankingService.importFromExcel(file, year,
                this.getCurrentAdminUserId(), Boolean.TRUE.equals(skipInvalid)));
    }
}
