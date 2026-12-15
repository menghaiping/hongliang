package com.yoao.plugin.hl.controller.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.enrollment.GetEnrollmentSchoolMajorPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentMajorPlanEntity;
import com.yoao.plugin.hl.service.enrollment.EnrollmentMajorPlanServiceImpl;
import com.yoao.plugin.hl.vo.enrollment.EnrollmentSchoolMajorSummaryVO;
import com.yoao.plugin.hl.vo.enrollment.GetEnrollmentMajorPlanPageResp;
import com.yoao.plugin.hl.vo.enrollment.GetEnrollmentSchoolMajorPlanRowResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 专业招生计划查询 前端控制器
 * </p>
 * <p>
 * 数据源为 enrollment_major_plan（招生年度 × 院校 × 考试专业类别）。
 * 计划数/学费/住宿费只有这一张表有真实数据，enrollment_school_major 的对应列因粒度
 * 不匹配（1 个类别代号对应多个国标专业）不可回填，所以本控制器的查询一律走新表。
 * 响应体用 GetEnrollmentMajorPlanPageResp / GetEnrollmentSchoolMajorPlanRowResp /
 * EnrollmentSchoolMajorSummaryVO，字段名与旧版一致，前端无需改动。
 * </p>
 *
 * @author system
 * @since 2026-11-01
 */
@RestController
@RequestMapping("/api/enrollment/majorPlan")
@Tag(name = "ENROLLMENT - 专业招生计划查询")
public class EnrollmentMajorPlanController extends BaseController {

    @Autowired
    private EnrollmentMajorPlanServiceImpl enrollmentMajorPlanService;

    @Operation(summary = "按专业查询招生计划", description = "根据专业名称查询各院校的招生计划人数、学制、学费、住宿费和办学性质")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/queryByMajor")
    public ApiResponse<IPage<GetEnrollmentMajorPlanPageResp>> queryByMajor(GetEnrollmentSchoolMajorPageReq req) {
        return ApiResponse.ok(enrollmentMajorPlanService.getMajorPlanPage(req));
    }

    @Operation(summary = "查询专业招生计划详情", description = "查询指定专业的详细信息，包括所有招生院校，按公办/民办排序")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getMajorPlanDetail")
    public ApiResponse<IPage<GetEnrollmentMajorPlanPageResp>> getMajorPlanDetail(GetEnrollmentSchoolMajorPageReq req) {
        return ApiResponse.ok(enrollmentMajorPlanService.getMajorPlanPage(req));
    }

    @Operation(summary = "按院校查询招生计划（门户页）", description = "门户页「院校招生计划查询」：一行 = 专业类别 × 计划类型（普通/退役士兵/建档立卡），含计划数、学制、学费、住宿费与院校类别；专业名已剥离「(学制三年)」括注，按类别代号 + 普通→退役→建档立卡 排序")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/queryBySchool")
    public ApiResponse<IPage<GetEnrollmentSchoolMajorPlanRowResp>> queryBySchool(GetEnrollmentSchoolMajorPageReq req) {
        return ApiResponse.ok(enrollmentMajorPlanService.getSchoolPlanPage(req));
    }

    @Operation(summary = "按专业查询招生计划（门户页）", description = "门户页「专业招生计划查询」：传 majorName，一行 = 院校 × 计划类型（普通/退役士兵/建档立卡），页面可直接渲染「商丘学院 39人 / 商丘学院【建档立卡】1人」；专业名已剥离「(学制三年)」括注，排序＝公办优先→校名→普通→退役→建档立卡。本接口是查询动作，会异步给该专业累计 +1 人次热度")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/queryByMajorRows")
    public ApiResponse<IPage<GetEnrollmentSchoolMajorPlanRowResp>> queryByMajorRows(GetEnrollmentSchoolMajorPageReq req) {
        return ApiResponse.ok(enrollmentMajorPlanService.getMajorPlanRows(req));
    }

    @Operation(summary = "查询专业热度", description = "该专业被查询过的累计人次（不限时间窗），供页面展示「该专业已被 N 人次查询过」；按 year + 专业名精确匹配，模糊词不归属到任何专业，返回 0")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getMajorHeat")
    public ApiResponse<Integer> getMajorHeat(Integer year, String majorName) {
        return ApiResponse.ok(enrollmentMajorPlanService.getMajorHeat(year, majorName));
    }

    @Operation(summary = "查询专业招生计划汇总", description = "统计该专业在所有院校的招生计划总数，按公办/民办分类")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getMajorPlanSummary")
    public ApiResponse<EnrollmentSchoolMajorSummaryVO> getMajorPlanSummary(GetEnrollmentSchoolMajorPageReq req) {
        return ApiResponse.ok(enrollmentMajorPlanService.getMajorPlanSummary(req));
    }

    @Operation(summary = "查询院校分布统计", description = "统计该专业在公办/民办院校的分布情况")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getSchoolDistribution")
    public ApiResponse<List<Map<String, Object>>> getSchoolDistribution(GetEnrollmentSchoolMajorPageReq req) {
        return ApiResponse.ok(enrollmentMajorPlanService.getMajorPlanDistribution(req));
    }

    @Operation(summary = "查询学费区间统计", description = "统计该专业的学费区间（最低、最高、平均）")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getTuitionRange")
    public ApiResponse<Map<String, Object>> getTuitionRange(GetEnrollmentSchoolMajorPageReq req) {
        return ApiResponse.ok(enrollmentMajorPlanService.getMajorPlanTuitionRange(req));
    }

    @Operation(summary = "查询专业列表", description = "根据专业名称模糊查询，用于前端自动补全；返回名已剥离「(学制三年)」括注，建议传 year 只取该年度有计划的专业")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getMajorList")
    public ApiResponse<List<String>> getMajorList(String majorName, Integer year) {
        return ApiResponse.ok(enrollmentMajorPlanService.getMajorNameList(majorName, year));
    }

    @Operation(summary = "查询院校列表", description = "根据院校名称模糊查询实际有招生计划的院校，用于前端自动补全；传 year 时只返回该年度有计划的院校（各年度院校集合不同：2023 年 50 所、2026 年 46 所）")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getSchoolList")
    public ApiResponse<List<String>> getSchoolList(String schoolName, Integer year) {
        return ApiResponse.ok(enrollmentMajorPlanService.getSchoolNameList(schoolName, year));
    }

    @Operation(summary = "查询可选年度", description = "返回已有招生计划数据的招生年度，供前端年份下拉，避免硬编码年份")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getYearList")
    public ApiResponse<List<Integer>> getYearList() {
        return ApiResponse.ok(enrollmentMajorPlanService.getYearList());
    }

    @Operation(summary = "分页查询招生计划明细", description = "后台管理用，一行 = 年度 × 招生院校代号 × 专业类别 × 计划类型")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getPage")
    public ApiResponse<IPage<EnrollmentMajorPlanEntity>> getPage(GetEnrollmentSchoolMajorPageReq req) {
        return ApiResponse.ok(enrollmentMajorPlanService.getPlanPage(req));
    }

    @Operation(summary = "新增招生计划", description = "人工补录一条招生计划，保存后标记为人工编辑，重跑 ETL 不覆盖")
    @AuthSystem(system = {AuthSystemType.ADMIN})
    @PostMapping(value = "/add")
    public ApiResponse<Boolean> add(@RequestBody @Valid EnrollmentMajorPlanEntity entity) {
        entity.setCreateBy(this.getCurrentAdminUserId());
        return ApiResponse.ok(enrollmentMajorPlanService.saveOrUpdateByManual(entity));
    }

    @Operation(summary = "修改招生计划", description = "根据ID修改招生计划，保存后标记为人工编辑，重跑 ETL 不覆盖")
    @AuthSystem(system = {AuthSystemType.ADMIN})
    @PutMapping(value = "/update")
    public ApiResponse<Boolean> update(@RequestBody @Valid EnrollmentMajorPlanEntity entity) {
        entity.setUpdateBy(this.getCurrentAdminUserId());
        return ApiResponse.ok(enrollmentMajorPlanService.saveOrUpdateByManual(entity));
    }

    @Operation(summary = "删除招生计划", description = "根据ID删除招生计划记录（逻辑删除）")
    @AuthSystem(system = {AuthSystemType.ADMIN})
    @DeleteMapping(value = "/delete/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Long id) {
        return ApiResponse.ok(enrollmentMajorPlanService.removeById(id));
    }
}
