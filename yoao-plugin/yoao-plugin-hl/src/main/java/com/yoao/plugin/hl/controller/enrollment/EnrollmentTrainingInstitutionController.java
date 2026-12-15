package com.yoao.plugin.hl.controller.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportResult;
import com.yoao.plugin.hl.dto.enrollment.GetTrainingBrandPageReq;
import com.yoao.plugin.hl.dto.enrollment.GetTrainingInstitutionPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentTrainingInstitutionEntity;
import com.yoao.plugin.hl.service.enrollment.EnrollmentTrainingInstitutionServiceImpl;
import com.yoao.plugin.hl.vo.enrollment.GetTrainingBrandDetailResp;
import com.yoao.plugin.hl.vo.enrollment.GetTrainingBrandListResp;
import com.yoao.plugin.hl.vo.enrollment.GetTrainingInstitutionPageResp;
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
 * 培训机构查询 前端控制器
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@RestController
@RequestMapping("/api/enrollment/trainingInstitution")
@Tag(name = "ENROLLMENT - 培训机构查询")
public class EnrollmentTrainingInstitutionController extends BaseController {

    @Autowired
    private EnrollmentTrainingInstitutionServiceImpl enrollmentTrainingInstitutionService;

    @Operation(summary = "分页查询培训机构", description = "查询河南省内专升本培训机构信息")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getPage")
    public ApiResponse<IPage<GetTrainingInstitutionPageResp>> getPage(GetTrainingInstitutionPageReq req) {
        return ApiResponse.ok(enrollmentTrainingInstitutionService.getTrainingInstitutionPage(req));
    }

    @Operation(summary = "查询培训机构详情", description = "根据ID查询培训机构详细信息")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getDetail")
    public ApiResponse<EnrollmentTrainingInstitutionEntity> getDetail(Long id) {
        return ApiResponse.ok(enrollmentTrainingInstitutionService.getInstitutionDetail(id));
    }

    @Operation(summary = "查询开课地区列表", description = "查询开课地区列表，用于前端下拉框")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getOpeningRegionList")
    public ApiResponse<List<String>> getOpeningRegionList(String openingRegion) {
        return ApiResponse.ok(enrollmentTrainingInstitutionService.getOpeningRegionList(openingRegion));
    }

    @Operation(summary = "查询机构名称列表", description = "根据机构名称模糊查询，用于前端自动补全")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getInstitutionNameList")
    public ApiResponse<List<String>> getInstitutionNameList(String institutionName) {
        return ApiResponse.ok(enrollmentTrainingInstitutionService.getInstitutionNameList(institutionName));
    }

    @Operation(summary = "查询培训机构统计", description = "统计机构总数、开课地区数量等")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getStatistics")
    public ApiResponse<Map<String, Object>> getStatistics(GetTrainingInstitutionPageReq req) {
        return ApiResponse.ok(enrollmentTrainingInstitutionService.getInstitutionStatistics(req));
    }

    @Operation(summary = "分页查询培训机构列表卡片（门户）",
            description = "对标门户培训机构列表：返回 logo、工商主体、机构名、地区标签、科目标签、收录年数")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getBrandPage")
    public ApiResponse<IPage<GetTrainingBrandListResp>> getBrandPage(GetTrainingBrandPageReq req) {
        return ApiResponse.ok(enrollmentTrainingInstitutionService.getBrandPage(req));
    }

    @Operation(summary = "查询培训机构详情（门户）",
            description = "对标门户品牌详情页：机构名、工商主体、电话、品牌介绍、开课地区/开设科目、校区列表")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getBrandDetail")
    public ApiResponse<GetTrainingBrandDetailResp> getBrandDetail(Long id) {
        return ApiResponse.ok(enrollmentTrainingInstitutionService.getBrandDetail(id));
    }

    @Operation(summary = "查询开设科目列表", description = "返回原子科目名，用于前端下拉框")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getCourseList")
    public ApiResponse<List<String>> getCourseList() {
        return ApiResponse.ok(enrollmentTrainingInstitutionService.getCourseList());
    }

    @Operation(summary = "新增培训机构", description = "新增一条培训机构信息；logo 会合并进 remark 的 logo= 键")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @PostMapping(value = "/add")
    public ApiResponse<Boolean> add(@RequestBody @Valid EnrollmentTrainingInstitutionEntity entity) {
        entity.setCreateBy(this.getCurrentAdminUserId());
        return ApiResponse.ok(enrollmentTrainingInstitutionService.saveInstitution(entity));
    }

    @Operation(summary = "修改培训机构", description = "根据ID修改培训机构信息；logo 会合并进 remark 的 logo= 键")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @PutMapping(value = "/update")
    public ApiResponse<Boolean> update(@RequestBody @Valid EnrollmentTrainingInstitutionEntity entity) {
        entity.setUpdateBy(this.getCurrentAdminUserId());
        return ApiResponse.ok(enrollmentTrainingInstitutionService.updateInstitution(entity));
    }

    @Operation(summary = "删除培训机构", description = "根据ID删除培训机构信息（逻辑删除）")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @DeleteMapping(value = "/delete/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Long id) {
        return ApiResponse.ok(enrollmentTrainingInstitutionService.removeById(id));
    }

    @Operation(summary = "下载培训机构导入模板",
            description = "withData=false 给空白模板（补录用）；true 给现有数据做底稿，改完直接导回")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/importTemplate")
    public void importTemplate(HttpServletResponse response,
                               @RequestParam(required = false, defaultValue = "false") Boolean withData) {
        enrollmentTrainingInstitutionService.writeImportTemplate(response, withData);
    }

    @Operation(summary = "导入培训机构",
            description = "上传按模板填写的 xlsx；按机构名称覆盖，可重复导入；不覆盖 remark（logo 存在里面）。skipInvalid=true 时跳过校验不通过的行")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE}, sign = false)
    @PostMapping(value = "/importExcel")
    public ApiResponse<EnrollmentImportResult> importExcel(@RequestParam(value = "file") MultipartFile file,
                                                           @RequestParam(required = false) Boolean skipInvalid) {
        return ApiResponse.ok(enrollmentTrainingInstitutionService.importFromExcel(file,
                this.getCurrentAdminUserId(), Boolean.TRUE.equals(skipInvalid)));
    }
}
