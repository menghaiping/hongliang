package com.yoao.plugin.hl.controller.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportResult;
import com.yoao.plugin.hl.dto.enrollment.GetEnrollmentSchoolPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentSchoolEntity;
import com.yoao.plugin.hl.service.enrollment.EnrollmentSchoolServiceImpl;
import com.yoao.plugin.hl.vo.enrollment.GetEnrollmentSchoolPageResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

/**
 * <p>
 * 招生院校维护 前端控制器
 * </p>
 *
 * @author system
 * @since 2026-11-01
 */
@RestController
@RequestMapping("/api/enrollment/school")
@Tag(name = "ENROLLMENT - 招生院校维护")
public class EnrollmentSchoolController extends BaseController {

    @Autowired
    private EnrollmentSchoolServiceImpl enrollmentSchoolService;

    @Operation(summary = "分页查询招生院校", description = "按院校名称、代码、类别、所在地、年度分页查询招生院校")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getPage")
    public ApiResponse<IPage<GetEnrollmentSchoolPageResp>> getPage(GetEnrollmentSchoolPageReq req) {
        return ApiResponse.ok(enrollmentSchoolService.getSchoolPage(req));
    }

    @Operation(summary = "查询招生院校详情", description = "根据ID查询招生院校详细信息")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getDetail")
    public ApiResponse<EnrollmentSchoolEntity> getDetail(Long id) {
        return ApiResponse.ok(enrollmentSchoolService.getSchoolDetail(id));
    }

    @Operation(summary = "新增招生院校", description = "新增一条院校年度快照")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @PostMapping(value = "/add")
    public ApiResponse<Boolean> add(@RequestBody @Valid EnrollmentSchoolEntity entity) {
        entity.setCreateBy(this.getCurrentAdminUserId());
        return ApiResponse.ok(enrollmentSchoolService.addSchool(entity));
    }

    @Operation(summary = "修改招生院校", description = "根据ID修改院校类别、所在地、招生网站等信息；body 里 syncAllYears=true 时把院校名称/类别/所在地/网址同步到该院校其余年度快照")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @PutMapping(value = "/update")
    public ApiResponse<Boolean> update(@RequestBody @Valid EnrollmentSchoolEntity entity) {
        entity.setUpdateBy(this.getCurrentAdminUserId());
        return ApiResponse.ok(enrollmentSchoolService.updateSchool(entity));
    }

    @Operation(summary = "删除招生院校", description = "根据ID删除招生院校记录（逻辑删除）")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @DeleteMapping(value = "/delete/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Long id) {
        return ApiResponse.ok(enrollmentSchoolService.removeById(id));
    }

    @Operation(summary = "下载招生院校导入模板",
            description = "withData=false 给空白模板（补录单条用）；true 给最新年度数据做底稿，改完直接导回")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/importTemplate")
    public void importTemplate(HttpServletResponse response,
                               @RequestParam(required = false) Integer year,
                               @RequestParam(required = false, defaultValue = "false") Boolean withData) {
        enrollmentSchoolService.writeImportTemplate(response, year, withData);
    }

    @Operation(summary = "导入招生院校",
            description = "上传按模板填写的 xlsx；按「院校代码 + 年度」覆盖，可重复导入。skipInvalid=true 时跳过校验不通过的行")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE}, sign = false)
    @PostMapping(value = "/importExcel")
    public ApiResponse<EnrollmentImportResult> importExcel(@RequestParam(value = "file") MultipartFile file,
                                                           @RequestParam Integer year,
                                                           @RequestParam(required = false) Boolean skipInvalid) {
        return ApiResponse.ok(enrollmentSchoolService.importFromExcel(file, year,
                this.getCurrentAdminUserId(), Boolean.TRUE.equals(skipInvalid)));
    }
}
