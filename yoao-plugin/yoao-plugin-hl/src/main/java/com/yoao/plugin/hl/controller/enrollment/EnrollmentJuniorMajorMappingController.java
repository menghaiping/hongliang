package com.yoao.plugin.hl.controller.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportResult;
import com.yoao.plugin.hl.dto.enrollment.GetJuniorMajorMappingPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentJuniorMajorMappingEntity;
import com.yoao.plugin.hl.service.enrollment.EnrollmentJuniorMajorMappingServiceImpl;
import com.yoao.plugin.hl.vo.enrollment.GetJuniorMajorFilterResp;
import com.yoao.plugin.hl.vo.enrollment.JuniorMajorMappingResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 专业对照与科目查询 前端控制器
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@RestController
@RequestMapping("/api/enrollment/juniorMajorMapping")
@Tag(name = "ENROLLMENT - 专业对照与科目查询")
public class EnrollmentJuniorMajorMappingController extends BaseController {

    @Autowired
    private EnrollmentJuniorMajorMappingServiceImpl enrollmentJuniorMajorMappingService;

    @Operation(summary = "分页查询专科专业可报考的本科专业", description = "根据专科专业名称查询可报考的本科专业列表，包含考试科目信息")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getPage")
    public ApiResponse<IPage<EnrollmentJuniorMajorMappingEntity>> getPage(GetJuniorMajorMappingPageReq req) {
        return ApiResponse.ok(enrollmentJuniorMajorMappingService.getJuniorMajorMappingPage(req));
    }

    @Operation(summary = "查询专业对照详情", description = "查询专科专业可报考的本科专业详情，包含考试科目和历年省控分数线")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getDetail")
    public ApiResponse<JuniorMajorMappingResp> getDetail(String juniorName) {
        return ApiResponse.ok(enrollmentJuniorMajorMappingService.getJuniorMajorMappingDetail(juniorName));
    }

    @Operation(summary = "报考专业筛选（门户页面）", description = "根据专科专业一次返回整页数据：可报考本科专业 + 专业代号 + 考试科目 + 上一年度省控线 + 报考年度公办/民办招生院校数及同比 + 招生院校明细（含城市）")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getFilterList")
    public ApiResponse<GetJuniorMajorFilterResp> getFilterList(String juniorName, Integer year, Integer scoreLineYear,
                                                               String examSubject, String schoolType) {
        return ApiResponse.ok(enrollmentJuniorMajorMappingService.getJuniorMajorFilterList(
                juniorName, year, scoreLineYear, examSubject, schoolType));
    }

    @Operation(summary = "查询专科专业列表", description = "根据专科专业名称模糊查询，用于前端自动补全")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getJuniorNameList")
    public ApiResponse<List<String>> getJuniorNameList(String juniorName) {
        return ApiResponse.ok(enrollmentJuniorMajorMappingService.getJuniorNameList(juniorName));
    }

    @Operation(summary = "查询本科专业列表", description = "根据本科专业名称模糊查询，用于前端自动补全")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getMajorNameList")
    public ApiResponse<List<String>> getMajorNameList(String majorName) {
        return ApiResponse.ok(enrollmentJuniorMajorMappingService.getMajorNameList(majorName));
    }

    @Operation(summary = "查询专科专业候选", description = "返回专科专业代码+名称，用于表单选中名称后联动回填代码；同名跨年换码时按 year 取码")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getJuniorOptions")
    public ApiResponse<List<Map<String, Object>>> getJuniorOptions(String keyword, Integer year) {
        return ApiResponse.ok(enrollmentJuniorMajorMappingService.getJuniorOptions(keyword, year));
    }

    @Operation(summary = "查询本科专业候选", description = "返回本科专业代码+名称，用于表单选中名称后联动回填代码；同名跨年换码时按 year 取码")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getMajorOptions")
    public ApiResponse<List<Map<String, Object>>> getMajorOptions(String keyword, Integer year) {
        return ApiResponse.ok(enrollmentJuniorMajorMappingService.getMajorOptions(keyword, year));
    }

    @Operation(summary = "查询历年省控分数线", description = "查询指定专业的历年省控分数线，用于折线图展示")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getScoreLineChart")
    public ApiResponse<List<Map<String, Object>>> getScoreLineChart(String majorCode) {
        return ApiResponse.ok(enrollmentJuniorMajorMappingService.getScoreLineChart(majorCode));
    }

    @Operation(summary = "新增专科→本科专业对照", description = "新增一条专科→本科专业对照映射记录；同一 (年份,专科,本科) 不允许重复")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @PostMapping(value = "/add")
    public ApiResponse<Boolean> add(@RequestBody @Valid EnrollmentJuniorMajorMappingEntity entity) {
        EnrollmentJuniorMajorMappingEntity dup = enrollmentJuniorMajorMappingService.findDuplicate(
                entity.getYear(), entity.getJuniorCode(), entity.getMajorCode(), null);
        if (dup != null) {
            return ApiResponse.fail("该年份下此专科→本科对照已存在（ID: " + dup.getId() + "），请直接编辑或换年度/专业");
        }
        entity.setCreateBy(this.getCurrentAdminUserId());
        return ApiResponse.ok(enrollmentJuniorMajorMappingService.save(entity));
    }

    @Operation(summary = "修改专科→本科专业对照", description = "根据ID修改专科→本科专业对照记录；同一 (年份,专科,本科) 不允许重复")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @PutMapping(value = "/update")
    public ApiResponse<Boolean> update(@RequestBody @Valid EnrollmentJuniorMajorMappingEntity entity) {
        EnrollmentJuniorMajorMappingEntity dup = enrollmentJuniorMajorMappingService.findDuplicate(
                entity.getYear(), entity.getJuniorCode(), entity.getMajorCode(), entity.getId());
        if (dup != null) {
            return ApiResponse.fail("该年份下此专科→本科对照已存在（ID: " + dup.getId() + "），不能重复");
        }
        entity.setUpdateBy(this.getCurrentAdminUserId());
        return ApiResponse.ok(enrollmentJuniorMajorMappingService.updateById(entity));
    }

    @Operation(summary = "删除专科→本科专业对照", description = "根据ID删除专科→本科专业对照记录（逻辑删除）")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @DeleteMapping(value = "/delete/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Long id) {
        return ApiResponse.ok(enrollmentJuniorMajorMappingService.removeById(id));
    }

    @Operation(summary = "下载专业对照导入模板",
            description = "withData=false 给空白模板（补录单条用）；true 给上一年度数据做底稿，改完直接导回")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/importTemplate")
    public void importTemplate(HttpServletResponse response,
                               @RequestParam(required = false) Integer year,
                               @RequestParam(required = false, defaultValue = "false") Boolean withData) {
        enrollmentJuniorMajorMappingService.writeImportTemplate(response, year, withData);
    }

    @Operation(summary = "导入专业对照",
            description = "上传按模板填写的 xlsx；按「年度 + 专科专业代码 + 本科专业代码」覆盖，可重复导入。skipInvalid=true 时跳过校验不通过的行")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE}, sign = false)
    @PostMapping(value = "/importExcel")
    public ApiResponse<EnrollmentImportResult> importExcel(@RequestParam(value = "file") MultipartFile file,
                                                           @RequestParam Integer year,
                                                           @RequestParam(required = false) Boolean skipInvalid) {
        return ApiResponse.ok(enrollmentJuniorMajorMappingService.importFromExcel(file, year,
                this.getCurrentAdminUserId(), Boolean.TRUE.equals(skipInvalid)));
    }
}
