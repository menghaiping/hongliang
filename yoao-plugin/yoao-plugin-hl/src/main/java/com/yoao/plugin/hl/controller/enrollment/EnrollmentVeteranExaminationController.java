package com.yoao.plugin.hl.controller.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportResult;
import com.yoao.plugin.hl.dto.enrollment.GetVeteranExaminationPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentVeteranExaminationEntity;
import com.yoao.plugin.hl.service.enrollment.EnrollmentVeteranExaminationServiceImpl;
import com.yoao.plugin.hl.vo.enrollment.GetVeteranExamBoardResp;
import com.yoao.plugin.hl.vo.enrollment.GetVeteranExaminationPageResp;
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
 * 退役士兵考查查询 前端控制器
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@RestController
@RequestMapping("/api/enrollment/veteranExamination")
@Tag(name = "ENROLLMENT - 退役士兵考查查询")
public class EnrollmentVeteranExaminationController extends BaseController {

    @Autowired
    private EnrollmentVeteranExaminationServiceImpl enrollmentVeteranExaminationService;

    @Operation(summary = "分页查询退役士兵考查", description = "查询退役大学生士兵免试联合考查高校及报考专业考查类别数据")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getPage")
    public ApiResponse<IPage<GetVeteranExaminationPageResp>> getPage(GetVeteranExaminationPageReq req) {
        return ApiResponse.ok(enrollmentVeteranExaminationService.getVeteranExaminationPage(req));
    }

    @Operation(summary = "查询考查类别列表", description = "获取指定年份的考查类别列表，用于前端筛选下拉框")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getExaminationCategoryList")
    public ApiResponse<List<String>> getExaminationCategoryList(Integer year) {
        return ApiResponse.ok(enrollmentVeteranExaminationService.getExaminationCategoryList(year));
    }

    @Operation(summary = "查询院校名称列表", description = "根据院校名称模糊查询，用于前端自动补全")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getSchoolNameList")
    public ApiResponse<List<String>> getSchoolNameList(String schoolName) {
        return ApiResponse.ok(enrollmentVeteranExaminationService.getSchoolNameList(schoolName));
    }

    @Operation(summary = "查询专业名称列表", description = "根据专业名称模糊查询，用于前端自动补全")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getMajorNameList")
    public ApiResponse<List<String>> getMajorNameList(String majorName) {
        return ApiResponse.ok(enrollmentVeteranExaminationService.getMajorNameList(majorName));
    }

    @Operation(summary = "查询退役士兵考查统计", description = "统计退役士兵考查的院校数、专业数、考查类别数和招生计划总数")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getStatistics")
    public ApiResponse<Map<String, Object>> getStatistics(GetVeteranExaminationPageReq req) {
        return ApiResponse.ok(enrollmentVeteranExaminationService.getVeteranExaminationStatistics(req));
    }

    @Operation(summary = "联合考查高校及类别（门户页面）", description = "按专业名 + 年度一次返回整页数据：年度下拉、考查类别、"
            + "牵头高校（从备注文本抽取）、配合高校（按拼音序编号，不含牵头校）、招生计划总数与考查方案文档链接")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getExaminationBoard")
    public ApiResponse<GetVeteranExamBoardResp> getExaminationBoard(String majorName, Integer year) {
        return ApiResponse.ok(enrollmentVeteranExaminationService.getVeteranExamBoard(majorName, year));
    }

    @Operation(summary = "新增退役士兵考查", description = "新增一条退役士兵考查记录")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @PostMapping(value = "/add")
    public ApiResponse<Boolean> add(@RequestBody @Valid EnrollmentVeteranExaminationEntity entity) {
        entity.setCreateBy(this.getCurrentAdminUserId());
        return ApiResponse.ok(enrollmentVeteranExaminationService.save(entity));
    }

    @Operation(summary = "修改退役士兵考查", description = "根据ID修改退役士兵考查记录")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @PutMapping(value = "/update")
    public ApiResponse<Boolean> update(@RequestBody @Valid EnrollmentVeteranExaminationEntity entity) {
        entity.setUpdateBy(this.getCurrentAdminUserId());
        return ApiResponse.ok(enrollmentVeteranExaminationService.updateById(entity));
    }

    @Operation(summary = "删除退役士兵考查", description = "根据ID删除退役士兵考查记录（逻辑删除）")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @DeleteMapping(value = "/delete/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Long id) {
        return ApiResponse.ok(enrollmentVeteranExaminationService.removeById(id));
    }

    @Operation(summary = "下载退役士兵考查导入模板", description = "withData=false 给空白模板（补录单条用）；"
            + "true 给上一年度数据做底稿，改完直接导回")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/importTemplate")
    public void importTemplate(HttpServletResponse response,
                               @RequestParam(required = false) Integer year,
                               @RequestParam(required = false, defaultValue = "false") Boolean withData) {
        enrollmentVeteranExaminationService.writeImportTemplate(response, year, withData);
    }

    @Operation(summary = "导入退役士兵考查", description = "上传按模板填写的 xlsx，按「年度 + 院校代码 + 专业名称 + 考查类别代码」"
            + "覆盖，可重复导入；skipInvalid=true 时跳过校验不通过的行")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE}, sign = false)
    @PostMapping(value = "/importExcel")
    public ApiResponse<EnrollmentImportResult> importExcel(@RequestParam(value = "file") MultipartFile file,
                                                           @RequestParam Integer year,
                                                           @RequestParam(required = false) Boolean skipInvalid) {
        return ApiResponse.ok(enrollmentVeteranExaminationService.importFromExcel(file, year,
                this.getCurrentAdminUserId(), Boolean.TRUE.equals(skipInvalid)));
    }
}
