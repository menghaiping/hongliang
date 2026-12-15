package com.yoao.plugin.hl.controller.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportResult;
import com.yoao.plugin.hl.dto.enrollment.GetSchoolAdmissionScorePageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentSchoolAdmissionScoreEntity;
import com.yoao.plugin.hl.service.enrollment.EnrollmentSchoolAdmissionScoreServiceImpl;
import com.yoao.plugin.hl.vo.enrollment.GetSchoolAdmissionScorePageResp;
import com.yoao.plugin.hl.vo.enrollment.GetSchoolScoreMatrixResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 院校录取分数查询 前端控制器
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@RestController
@RequestMapping("/api/enrollment/schoolAdmissionScore")
@Tag(name = "ENROLLMENT - 院校录取分数查询")
public class EnrollmentSchoolAdmissionScoreController extends BaseController {

    @Autowired
    private EnrollmentSchoolAdmissionScoreServiceImpl enrollmentSchoolAdmissionScoreService;

    @Operation(summary = "分页查询院校录取分数", description = "根据专业名称、院校名称和年份查询各院校的实际录取最低分数")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getPage")
    public ApiResponse<IPage<GetSchoolAdmissionScorePageResp>> getPage(GetSchoolAdmissionScorePageReq req) {
        return ApiResponse.ok(enrollmentSchoolAdmissionScoreService.getSchoolAdmissionScorePage(req));
    }

    @Operation(summary = "查询历年录取分数", description = "根据专业代码和院校代码查询历年录取分数，用于前端折线图展示")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getScoreHistory")
    public ApiResponse<List<EnrollmentSchoolAdmissionScoreEntity>> getScoreHistory(String majorCode, String schoolCode) {
        return ApiResponse.ok(enrollmentSchoolAdmissionScoreService.getScoreHistoryByMajorAndSchool(majorCode, schoolCode));
    }

    @Operation(summary = "查询专业名称列表", description = "根据专业名称模糊查询，用于前端自动补全。baseName=true 时只返回剥掉「（建档立卡）」等计划类型后缀的基名（门户页用），默认 false 返回原完整名（后台维护页用）")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getMajorNameList")
    public ApiResponse<List<String>> getMajorNameList(String majorName, Boolean baseName) {
        return ApiResponse.ok(enrollmentSchoolAdmissionScoreService.getMajorNameList(majorName, baseName));
    }

    @Operation(summary = "按专业查询院校录取分数矩阵（门户页）", description = "门户页「院校录取分数线查询」：传专业名（完整名/基名/不完整关键词都行），一次返回整张「院校 × 年度」交叉表。行 = 院校 × 计划类型（普通计划/建档立卡），列 = 年度（默认以三表最大年度为锚点往回 5 年），单元格三态：SCORE 已公布 / NOT_PUBLISHED 未公布 / NOT_ENROLLED 未招生；同时带出省控线行、命中名称列表（供「本专业存在多个名称」提示）与该专业累计热度")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getSchoolScoreMatrix")
    public ApiResponse<GetSchoolScoreMatrixResp> getSchoolScoreMatrix(String majorName, Integer startYear,
                                                                     Integer endYear, String planTypes) {
        return ApiResponse.ok(enrollmentSchoolAdmissionScoreService.getSchoolScoreMatrix(
                majorName, startYear, endYear, splitPlanTypes(planTypes)));
    }

    @Operation(summary = "查询专业累计热度", description = "门户页「该专业已被 N 人次查询过」：跨年度汇总本科专业级热度行，与本页矩阵查询共用同一套键")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getMajorHeat")
    public ApiResponse<Integer> getMajorHeat(String majorName) {
        return ApiResponse.ok(enrollmentSchoolAdmissionScoreService.getMajorHeat(majorName));
    }

    @Operation(summary = "查询院校名称列表", description = "根据院校名称模糊查询，用于前端自动补全")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getSchoolNameList")
    public ApiResponse<List<String>> getSchoolNameList(String schoolName) {
        return ApiResponse.ok(enrollmentSchoolAdmissionScoreService.getSchoolNameList(schoolName));
    }

    @Operation(summary = "查询录取分数统计", description = "统计该专业的录取分数区间（最低、最高、平均）")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getScoreStatistics")
    public ApiResponse<Map<String, Object>> getScoreStatistics(GetSchoolAdmissionScorePageReq req) {
        return ApiResponse.ok(enrollmentSchoolAdmissionScoreService.getMajorScoreStatistics(req));
    }

    @Operation(summary = "新增院校录取分数", description = "新增一条院校录取分数记录")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @PostMapping(value = "/add")
    public ApiResponse<Boolean> add(@RequestBody @Valid EnrollmentSchoolAdmissionScoreEntity entity) {
        entity.setCreateBy(this.getCurrentAdminUserId());
        return ApiResponse.ok(enrollmentSchoolAdmissionScoreService.save(entity));
    }

    @Operation(summary = "修改院校录取分数", description = "根据ID修改院校录取分数记录")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @PutMapping(value = "/update")
    public ApiResponse<Boolean> update(@RequestBody @Valid EnrollmentSchoolAdmissionScoreEntity entity) {
        entity.setUpdateBy(this.getCurrentAdminUserId());
        return ApiResponse.ok(enrollmentSchoolAdmissionScoreService.updateById(entity));
    }

    @Operation(summary = "删除院校录取分数", description = "根据ID删除院校录取分数记录（逻辑删除）")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @DeleteMapping(value = "/delete/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Long id) {
        return ApiResponse.ok(enrollmentSchoolAdmissionScoreService.removeById(id));
    }

    @Operation(summary = "下载院校录取分数导入模板",
            description = "withData=false 给空白模板（补录单条用）；true 给上一年度数据做底稿，改完直接导回")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/importTemplate")
    public void importTemplate(HttpServletResponse response,
                               @RequestParam(required = false) Integer year,
                               @RequestParam(required = false, defaultValue = "false") Boolean withData) {
        enrollmentSchoolAdmissionScoreService.writeImportTemplate(response, year, withData);
    }

    @Operation(summary = "导入院校录取分数",
            description = "上传按模板填写的 xlsx；按「院校（代码优先）+ 专业名称 + 年度」覆盖，可重复导入。skipInvalid=true 时跳过校验不通过的行")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE}, sign = false)
    @PostMapping(value = "/importExcel")
    public ApiResponse<EnrollmentImportResult> importExcel(@RequestParam(value = "file") MultipartFile file,
                                                           @RequestParam Integer year,
                                                           @RequestParam(required = false) Boolean skipInvalid) {
        return ApiResponse.ok(enrollmentSchoolAdmissionScoreService.importFromExcel(file, year,
                this.getCurrentAdminUserId(), Boolean.TRUE.equals(skipInvalid)));
    }

    /**
     * 拆分前端传的计划类型：兼容「normal,poverty」逗号串与重复参数两种写法
     *
     * @param planTypes 逗号分隔的计划类型
     * @return 计划类型列表，为空时返回 null 由 Service 走默认值
     */
    private List<String> splitPlanTypes(String planTypes) {
        if (planTypes == null || planTypes.trim().isEmpty()) {
            return null;
        }
        List<String> result = new ArrayList<>();
        for (String item : planTypes.split(",")) {
            if (!item.trim().isEmpty()) {
                result.add(item.trim());
            }
        }
        return result;
    }
}
