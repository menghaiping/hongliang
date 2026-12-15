package com.yoao.plugin.hl.controller.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.enrollment.GetMajorFilterPageReq;
import com.yoao.plugin.hl.service.enrollment.EnrollmentMajorFilterServiceImpl;
import com.yoao.plugin.hl.vo.enrollment.GetMajorFilterPageResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 报考专业筛选查询 前端控制器
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@RestController
@RequestMapping("/api/enrollment/majorFilter")
@Tag(name = "ENROLLMENT - 报考专业筛选查询")
public class EnrollmentMajorFilterController extends BaseController {

    @Autowired
    private EnrollmentMajorFilterServiceImpl enrollmentMajorFilterService;

    @Operation(summary = "分页查询报考专业筛选", description = "根据专科专业、考试科目、就读城市和办学性质筛选可报考的本科专业")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getPage")
    public ApiResponse<IPage<GetMajorFilterPageResp>> getPage(GetMajorFilterPageReq req) {
        return ApiResponse.ok(enrollmentMajorFilterService.getMajorFilterPage(req));
    }

    @Operation(summary = "查询考试科目列表", description = "获取指定年份的考试科目列表，用于前端筛选下拉框")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getExamSubjectList")
    public ApiResponse<List<String>> getExamSubjectList(Integer year) {
        return ApiResponse.ok(enrollmentMajorFilterService.getExamSubjectList(year));
    }

    @Operation(summary = "查询就读城市列表", description = "获取指定年份的就读城市列表，用于前端筛选下拉框")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getStudyCityList")
    public ApiResponse<List<String>> getStudyCityList(Integer year) {
        return ApiResponse.ok(enrollmentMajorFilterService.getStudyCityList(year));
    }

    @Operation(summary = "查询办学性质列表", description = "获取指定年份的办学性质列表，用于前端筛选下拉框")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getSchoolTypeList")
    public ApiResponse<List<String>> getSchoolTypeList(Integer year) {
        return ApiResponse.ok(enrollmentMajorFilterService.getSchoolTypeList(year));
    }

    @Operation(summary = "查询专科专业名称列表", description = "根据专科专业名称模糊查询，用于前端自动补全")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getJuniorNameList")
    public ApiResponse<List<String>> getJuniorNameList(String juniorName) {
        return ApiResponse.ok(enrollmentMajorFilterService.getJuniorNameList(juniorName));
    }
}
