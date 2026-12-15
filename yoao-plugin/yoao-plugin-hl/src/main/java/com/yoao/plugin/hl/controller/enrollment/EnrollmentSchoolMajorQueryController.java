package com.yoao.plugin.hl.controller.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.enrollment.GetEnrollmentSchoolMajorPageReq;
import com.yoao.plugin.hl.service.enrollment.EnrollmentSchoolMajorServiceImpl;
import com.yoao.plugin.hl.vo.enrollment.GetEnrollmentSchoolMajorPageResp;
import com.yoao.plugin.hl.vo.enrollment.GetEnrollmentSchoolMajorStatResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 招生院校与专业查询 前端控制器（门户 / 小程序）
 * </p>
 * <p>
 * 数据源是 enrollment_school_major（招生年度 × 院校 × 国标本科专业），不是 enrollment_major_plan：
 * 计划表只到 2026、且没有师范/艺术标记，专业名也是「考试专业类别」口径，撑不起本页的
 * 「附注」列与当年度一览；本页也不展示计划数与学费（那属于 /api/enrollment/majorPlan）。
 * 详见 EnrollmentSchoolMajorMapper.xml 门户段注释。
 * </p>
 * <p>
 * 所有列表接口都钉单一招生年度：请求未传 year 时取库内最新年度，避免同一年度切换导致院校重复出行。
 * </p>
 * <p>
 * 路径与后台 CRUD 的 EnrollmentSchoolMajorController 分开：本类只读、面向门户/小程序，
 * 前缀是 /api/enrollment/schoolMajorQuery；后台增删改查仍在 /api/enrollment/schoolMajor。
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@RestController
@RequestMapping("/api/enrollment/schoolMajorQuery")
@Tag(name = "ENROLLMENT - 招生院校与专业查询")
public class EnrollmentSchoolMajorQueryController extends BaseController {

    @Autowired
    private EnrollmentSchoolMajorServiceImpl enrollmentSchoolMajorService;

    @Operation(summary = "按本科专业名称查询招生院校", description = "门户页 Tab1「本科专业名称」：返回招生该专业的院校一览，含类别、学制、就读地、师范/艺术附注与备注")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/queryByMajorName")
    public ApiResponse<IPage<GetEnrollmentSchoolMajorPageResp>> queryByMajorName(GetEnrollmentSchoolMajorPageReq req) {
        return ApiResponse.ok(enrollmentSchoolMajorService.getPortalPage(req));
    }

    @Operation(summary = "按本科院校名称查询招生专业", description = "门户页 Tab2「本科院校名称」：返回该院校当年度的招生专业一览，含学制、就读地、师范/艺术附注与备注")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/queryBySchoolName")
    public ApiResponse<IPage<GetEnrollmentSchoolMajorPageResp>> queryBySchoolName(GetEnrollmentSchoolMajorPageReq req) {
        return ApiResponse.ok(enrollmentSchoolMajorService.getPortalPage(req));
    }

    @Operation(summary = "查询页面统计", description = "门户页标题年度、院校合计数量（公办 X 所，民办 Y 所，共 Z 所）、专业数与专业热度")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getStat")
    public ApiResponse<GetEnrollmentSchoolMajorStatResp> getStat(GetEnrollmentSchoolMajorPageReq req) {
        return ApiResponse.ok(enrollmentSchoolMajorService.getPortalStat(req));
    }

    @Operation(summary = "查询院校列表", description = "按招生年度返回实际有数据的院校名，用于自动补全；不传 year 时取最新年度")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getSchoolList")
    public ApiResponse<List<String>> getSchoolList(String schoolName, Integer year) {
        return ApiResponse.ok(enrollmentSchoolMajorService.getPortalSchoolNameList(schoolName, year));
    }

    @Operation(summary = "查询专业列表", description = "按招生年度返回实际有数据的专业名，用于自动补全；不传 year 时取最新年度")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getMajorList")
    public ApiResponse<List<String>> getMajorList(String majorName, Integer year) {
        return ApiResponse.ok(enrollmentSchoolMajorService.getPortalMajorNameList(majorName, year));
    }

    @Operation(summary = "查询可选年度", description = "返回门户页可查询的招生年度（倒序），前端标题与年份切换用，避免硬编码年度")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getYearList")
    public ApiResponse<List<Integer>> getYearList() {
        return ApiResponse.ok(enrollmentSchoolMajorService.getPortalYearList());
    }
}
