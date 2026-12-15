package com.yoao.plugin.hl.controller.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportResult;
import com.yoao.plugin.hl.dto.enrollment.GetEnrollmentSchoolMajorPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentSchoolMajorEntity;
import com.yoao.plugin.hl.service.enrollment.EnrollmentSchoolMajorServiceImpl;
import com.yoao.plugin.hl.vo.enrollment.EnrollmentSchoolMajorSummaryVO;
import com.yoao.plugin.hl.vo.enrollment.GetEnrollmentSchoolMajorPageResp;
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
 * 院校招生计划查询 前端控制器
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@RestController
@RequestMapping("/api/enrollment/schoolMajor")
@Tag(name = "ENROLLMENT - 院校招生计划查询")
public class EnrollmentSchoolMajorController extends BaseController {

    @Autowired
    private EnrollmentSchoolMajorServiceImpl enrollmentSchoolMajorService;

    @Operation(summary = "分页查询院校招生计划", description = "根据年份、专业名称、院校名称等条件分页查询院校招生计划")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getPage")
    public ApiResponse<IPage<GetEnrollmentSchoolMajorPageResp>> getPage(GetEnrollmentSchoolMajorPageReq req) {
        return ApiResponse.ok(enrollmentSchoolMajorService.getSchoolMajorPage(req));
    }

    @Operation(summary = "查询招生计划汇总统计", description = "根据查询条件统计公办、民办、合计的招生计划数")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getSummary")
    public ApiResponse<EnrollmentSchoolMajorSummaryVO> getSummary(GetEnrollmentSchoolMajorPageReq req) {
        return ApiResponse.ok(enrollmentSchoolMajorService.getSchoolMajorSummary(req));
    }

    @Operation(summary = "查询专业名称列表", description = "根据专业名称模糊查询，用于前端自动补全")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getMajorNameList")
    public ApiResponse<List<String>> getMajorNameList(String majorName) {
        return ApiResponse.ok(enrollmentSchoolMajorService.getMajorNameList(majorName));
    }

    @Operation(summary = "新增院校招生专业", description = "新增一条院校招生专业记录")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @PostMapping(value = "/add")
    public ApiResponse<Boolean> add(@RequestBody @Valid EnrollmentSchoolMajorEntity entity) {
        entity.setCreateBy(this.getCurrentAdminUserId());
        return ApiResponse.ok(enrollmentSchoolMajorService.save(entity));
    }

    @Operation(summary = "修改院校招生专业", description = "根据ID修改院校招生专业记录")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @PutMapping(value = "/update")
    public ApiResponse<Boolean> update(@RequestBody @Valid EnrollmentSchoolMajorEntity entity) {
        entity.setUpdateBy(this.getCurrentAdminUserId());
        return ApiResponse.ok(enrollmentSchoolMajorService.updateById(entity));
    }

    @Operation(summary = "删除院校招生专业", description = "根据ID删除院校招生专业记录（逻辑删除）")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @DeleteMapping(value = "/delete/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Long id) {
        return ApiResponse.ok(enrollmentSchoolMajorService.removeById(id));
    }

    @Operation(summary = "下载院校招生专业（招生计划）导入模板",
            description = "withData=false 给空白模板（补录单条用）；true 给上一年度数据做底稿，改完直接导回")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/importTemplate")
    public void importTemplate(HttpServletResponse response,
                               @RequestParam(required = false) Integer year,
                               @RequestParam(required = false, defaultValue = "false") Boolean withData) {
        enrollmentSchoolMajorService.writeImportTemplate(response, year, withData);
    }

    @Operation(summary = "导入院校招生专业（招生计划）",
            description = "上传按模板填写的 xlsx；按「院校代码 + 专业代码 + 年度」覆盖，可重复导入。skipInvalid=true 时跳过校验不通过的行")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE}, sign = false)
    @PostMapping(value = "/importExcel")
    public ApiResponse<EnrollmentImportResult> importExcel(@RequestParam(value = "file") MultipartFile file,
                                                           @RequestParam Integer year,
                                                           @RequestParam(required = false) Boolean skipInvalid) {
        return ApiResponse.ok(enrollmentSchoolMajorService.importFromExcel(file, year,
                this.getCurrentAdminUserId(), Boolean.TRUE.equals(skipInvalid)));
    }
}
