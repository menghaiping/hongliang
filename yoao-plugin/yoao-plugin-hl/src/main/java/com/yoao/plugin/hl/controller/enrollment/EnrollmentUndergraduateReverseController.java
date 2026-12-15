package com.yoao.plugin.hl.controller.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.enrollment.GetUndergraduateReverseQueryReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentJuniorMajorMappingEntity;
import com.yoao.plugin.hl.service.enrollment.EnrollmentUndergraduateReverseServiceImpl;
import com.yoao.plugin.hl.vo.enrollment.GetUndergraduateReverseBoardResp;
import com.yoao.plugin.hl.vo.enrollment.GetUndergraduateReverseQueryResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 本科反向查询 前端控制器
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@RestController
@RequestMapping("/api/enrollment/undergraduateReverse")
@Tag(name = "ENROLLMENT - 本科反向查询")
public class EnrollmentUndergraduateReverseController extends BaseController {

    @Autowired
    private EnrollmentUndergraduateReverseServiceImpl enrollmentUndergraduateReverseService;

    @Operation(summary = "分页查询本科反向查询", description = "查询本科专业所接收的专科专业列表")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getPage")
    public ApiResponse<IPage<EnrollmentJuniorMajorMappingEntity>> getPage(GetUndergraduateReverseQueryReq req) {
        return ApiResponse.ok(enrollmentUndergraduateReverseService.getUndergraduateReversePage(req));
    }

    @Operation(summary = "查询本科专业可接收的专科专业", description = "根据本科专业代码查询可接收的专科专业列表及考试科目")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getJuniorMajorList")
    public ApiResponse<GetUndergraduateReverseQueryResp> getJuniorMajorList(String majorCode, Integer year) {
        return ApiResponse.ok(enrollmentUndergraduateReverseService.getJuniorMajorListByMajorCode(majorCode, year));
    }

    @Operation(summary = "查询本科专业名称列表", description = "根据本科专业名称模糊查询，用于前端自动补全")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getMajorNameList")
    public ApiResponse<List<String>> getMajorNameList(String majorName) {
        return ApiResponse.ok(enrollmentUndergraduateReverseService.getMajorNameList(majorName));
    }

    @Operation(summary = "查询专科专业名称列表", description = "根据专科专业名称模糊查询，用于前端自动补全")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getJuniorNameList")
    public ApiResponse<List<String>> getJuniorNameList(String juniorName) {
        return ApiResponse.ok(enrollmentUndergraduateReverseService.getJuniorNameList(juniorName));
    }

    @Operation(summary = "本科反向查询页（门户页面）", description = "按本科专业名 + 年度一次返回整页数据：年度下拉、专业代号与考试科目、"
            + "可报考的专科专业（拼音序编号）、专业热度与历年省控分数线")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getReverseBoard")
    public ApiResponse<GetUndergraduateReverseBoardResp> getReverseBoard(String majorName, Integer year) {
        return ApiResponse.ok(enrollmentUndergraduateReverseService.getReverseBoard(majorName, year));
    }

    @Operation(summary = "查询本科专业统计", description = "统计本科专业数量、专科专业数量和考试科目数量")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getStatistics")
    public ApiResponse<Map<String, Object>> getStatistics(GetUndergraduateReverseQueryReq req) {
        return ApiResponse.ok(enrollmentUndergraduateReverseService.getUndergraduateStatistics(req));
    }
}
