package com.yoao.plugin.hl.controller.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.enrollment.GetJuniorHeatBoardReq;
import com.yoao.plugin.hl.dto.enrollment.GetMajorCompetitionHeatPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentMajorCompetitionHeatEntity;
import com.yoao.plugin.hl.service.enrollment.EnrollmentMajorCompetitionHeatServiceImpl;
import com.yoao.plugin.hl.vo.enrollment.GetJuniorHeatBoardResp;
import com.yoao.plugin.hl.vo.enrollment.GetMajorCompetitionHeatPageResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 专业竞争热度查询 前端控制器
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@RestController
@RequestMapping("/api/enrollment/competitionHeat")
@Tag(name = "ENROLLMENT - 专业竞争热度查询")
public class EnrollmentMajorCompetitionHeatController extends BaseController {

    @Autowired
    private EnrollmentMajorCompetitionHeatServiceImpl enrollmentMajorCompetitionHeatService;

    @Operation(summary = "分页查询专业竞争热度", description = "根据大数据统计查询专科对照本科各专业的关注度")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getPage")
    public ApiResponse<IPage<GetMajorCompetitionHeatPageResp>> getPage(GetMajorCompetitionHeatPageReq req) {
        return ApiResponse.ok(enrollmentMajorCompetitionHeatService.getMajorCompetitionHeatPage(req));
    }

    @Operation(summary = "查询专业竞争热度详情", description = "根据本科专业代码查询该专业的竞争热度详情")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getDetail")
    public ApiResponse<EnrollmentMajorCompetitionHeatEntity> getDetail(String majorCode, Integer year) {
        return ApiResponse.ok(enrollmentMajorCompetitionHeatService.getCompetitionHeatDetail(majorCode, year));
    }

    @Operation(summary = "查询竞争热度等级分布", description = "查询指定年份的竞争热度等级分布统计")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getHeatLevelDistribution")
    public ApiResponse<List<Map<String, Object>>> getHeatLevelDistribution(Integer year) {
        return ApiResponse.ok(enrollmentMajorCompetitionHeatService.getHeatLevelDistribution(year));
    }

    @Operation(summary = "查询Top N热门专业", description = "查询指定年份关注度最高的Top N专业")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getTopHotMajors")
    public ApiResponse<List<EnrollmentMajorCompetitionHeatEntity>> getTopHotMajors(Integer year, Integer limit) {
        return ApiResponse.ok(enrollmentMajorCompetitionHeatService.getTopHotMajors(year, limit));
    }

    @Operation(summary = "查询专业名称列表", description = "根据专业名称模糊查询，用于前端自动补全")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getMajorNameList")
    public ApiResponse<List<String>> getMajorNameList(String majorName) {
        return ApiResponse.ok(enrollmentMajorCompetitionHeatService.getMajorNameList(majorName));
    }

    @Operation(summary = "查询专业竞争热度统计", description = "统计专业数量、平均关注度、平均报录比和热度等级分布")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getStatistics")
    public ApiResponse<Map<String, Object>> getStatistics(GetMajorCompetitionHeatPageReq req) {
        return ApiResponse.ok(enrollmentMajorCompetitionHeatService.getCompetitionHeatStatistics(req));
    }

    @Operation(summary = "专科专业名自动补全", description = "门户「专业竞争热度查询」页输入的是专科专业名，模糊匹配对照表返回，最多 20 条")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getJuniorNameList")
    public ApiResponse<List<String>> getJuniorNameList(String juniorName) {
        return ApiResponse.ok(enrollmentMajorCompetitionHeatService.getJuniorNameList(juniorName));
    }

    @Operation(summary = "专科专业竞争热度看板", description = "一次返回「对照专业关注热度」与「对照专业招生计划」两张图的数据（门户专业竞争热度查询页）")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getJuniorHeatBoard")
    public ApiResponse<GetJuniorHeatBoardResp> getJuniorHeatBoard(GetJuniorHeatBoardReq req) {
        return ApiResponse.ok(enrollmentMajorCompetitionHeatService.getJuniorHeatBoard(req));
    }

    @Operation(summary = "新增专业竞争热度", description = "新增一条专业竞争热度记录")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @PostMapping(value = "/add")
    public ApiResponse<Boolean> add(@RequestBody @Valid EnrollmentMajorCompetitionHeatEntity entity) {
        entity.setCreateBy(this.getCurrentAdminUserId());
        return ApiResponse.ok(enrollmentMajorCompetitionHeatService.save(entity));
    }

    @Operation(summary = "修改专业竞争热度", description = "根据ID修改专业竞争热度记录")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @PutMapping(value = "/update")
    public ApiResponse<Boolean> update(@RequestBody @Valid EnrollmentMajorCompetitionHeatEntity entity) {
        entity.setUpdateBy(this.getCurrentAdminUserId());
        return ApiResponse.ok(enrollmentMajorCompetitionHeatService.updateById(entity));
    }

    @Operation(summary = "删除专业竞争热度", description = "根据ID删除专业竞争热度记录（逻辑删除）")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @DeleteMapping(value = "/delete/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Long id) {
        return ApiResponse.ok(enrollmentMajorCompetitionHeatService.removeById(id));
    }
}
