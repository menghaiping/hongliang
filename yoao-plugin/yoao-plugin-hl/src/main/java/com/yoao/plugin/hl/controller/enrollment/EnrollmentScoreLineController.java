package com.yoao.plugin.hl.controller.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportResult;
import com.yoao.plugin.hl.dto.enrollment.GetScoreLinePageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentScoreLineEntity;
import com.yoao.plugin.hl.service.enrollment.EnrollmentScoreLineServiceImpl;
import com.yoao.plugin.hl.vo.enrollment.GetScoreLinePageResp;
import com.yoao.plugin.hl.vo.enrollment.GetScoreLineTrendResp;
import com.yoao.plugin.hl.vo.enrollment.ScoreLineChartResp;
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
 * 省控分数线查询 前端控制器
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@RestController
@RequestMapping("/api/enrollment/scoreLine")
@Tag(name = "ENROLLMENT - 省控分数线查询")
public class EnrollmentScoreLineController extends BaseController {

    @Autowired
    private EnrollmentScoreLineServiceImpl enrollmentScoreLineService;

    @Operation(summary = "分页查询省控分数线", description = "根据专业名称和年份查询省控分数线列表")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getPage")
    public ApiResponse<IPage<GetScoreLinePageResp>> getPage(GetScoreLinePageReq req) {
        return ApiResponse.ok(enrollmentScoreLineService.getScoreLinePage(req));
    }

    @Operation(summary = "查询历年省控分数线折线图", description = "根据专业代码查询历年省控分数线，用于前端折线图展示")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getChart")
    public ApiResponse<ScoreLineChartResp> getChart(String majorCode) {
        return ApiResponse.ok(enrollmentScoreLineService.getScoreLineChart(majorCode));
    }

    @Operation(summary = "按专业名查询逐年省控线（门户页）", description = "门户页「省控最低录取分数线查询」：传专业名（完整名/基名/不完整关键词都行），返回逐年分数（年份倒序）、实际命中的完整专业名（供页面提示「本专业存在多个名称，显示结果已包含：…」）、数据覆盖的起止年度与该专业累计热度。每次查询会给该专业计入 1 人次热度")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getTrendByMajorName")
    public ApiResponse<GetScoreLineTrendResp> getTrendByMajorName(String majorName) {
        return ApiResponse.ok(enrollmentScoreLineService.getTrendByMajorName(majorName));
    }

    @Operation(summary = "查询专业热度", description = "该专业被查询过的累计人次（跨年度汇总，不限时间窗），供页面展示「该专业已被 N 人次查询过」")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getMajorHeat")
    public ApiResponse<Integer> getMajorHeat(String majorName) {
        return ApiResponse.ok(enrollmentScoreLineService.getMajorHeat(majorName));
    }

    @Operation(summary = "查询专业名称列表", description = "根据专业名称模糊查询，用于前端自动补全；传 baseName=true 时只返基名（剥掉「（含计算机应用工程）」这类别名括注），与 getTrendByMajorName 的查询口径一致")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/getMajorNameList")
    public ApiResponse<List<String>> getMajorNameList(String majorName, Boolean baseName) {
        return ApiResponse.ok(enrollmentScoreLineService.getMajorNameList(majorName, baseName));
    }

    @Operation(summary = "新增省控分数线", description = "新增一条省控分数线记录")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @PostMapping(value = "/add")
    public ApiResponse<Boolean> add(@RequestBody @Valid EnrollmentScoreLineEntity entity) {
        entity.setCreateBy(this.getCurrentAdminUserId());
        return ApiResponse.ok(enrollmentScoreLineService.save(entity));
    }

    @Operation(summary = "修改省控分数线", description = "根据ID修改省控分数线记录")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @PutMapping(value = "/update")
    public ApiResponse<Boolean> update(@RequestBody @Valid EnrollmentScoreLineEntity entity) {
        entity.setUpdateBy(this.getCurrentAdminUserId());
        return ApiResponse.ok(enrollmentScoreLineService.updateById(entity));
    }

    @Operation(summary = "删除省控分数线", description = "根据ID删除省控分数线记录（逻辑删除）")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @DeleteMapping(value = "/delete/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Long id) {
        return ApiResponse.ok(enrollmentScoreLineService.removeById(id));
    }

    @Operation(summary = "下载省控分数线导入模板",
            description = "withData=false 给空白模板（补录单条用）；true 给最新年度数据做底稿，改完直接导回")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE})
    @GetMapping(value = "/importTemplate")
    public void importTemplate(HttpServletResponse response,
                               @RequestParam(required = false) Integer year,
                               @RequestParam(required = false, defaultValue = "false") Boolean withData) {
        enrollmentScoreLineService.writeImportTemplate(response, year, withData);
    }

    @Operation(summary = "导入省控分数线",
            description = "上传按模板填写的 xlsx；按「本科专业代码 + 年度」覆盖，可重复导入。skipInvalid=true 时跳过校验不通过的行")
    @AuthSystem(system = {AuthSystemType.ADMIN, AuthSystemType.MOBILE}, sign = false)
    @PostMapping(value = "/importExcel")
    public ApiResponse<EnrollmentImportResult> importExcel(@RequestParam(value = "file") MultipartFile file,
                                                           @RequestParam Integer year,
                                                           @RequestParam(required = false) Boolean skipInvalid) {
        return ApiResponse.ok(enrollmentScoreLineService.importFromExcel(file, year,
                this.getCurrentAdminUserId(), Boolean.TRUE.equals(skipInvalid)));
    }
}
