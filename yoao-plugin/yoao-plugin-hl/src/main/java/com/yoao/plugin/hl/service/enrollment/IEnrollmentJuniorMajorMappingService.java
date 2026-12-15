package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.yoao.plugin.hl.dto.enrollment.GetJuniorMajorMappingPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentJuniorMajorMappingEntity;
import com.yoao.plugin.hl.vo.enrollment.GetJuniorMajorFilterResp;
import com.yoao.plugin.hl.vo.enrollment.JuniorMajorMappingResp;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 专业对照与科目 Service 接口
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
public interface IEnrollmentJuniorMajorMappingService extends IService<EnrollmentJuniorMajorMappingEntity> {

    /**
     * 分页查询专科专业可报考的本科专业列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    IPage<EnrollmentJuniorMajorMappingEntity> getJuniorMajorMappingPage(GetJuniorMajorMappingPageReq req);

    /**
     * 查询专科专业名称列表（用于自动补全）
     *
     * @param juniorName 专科专业名称
     * @return 专科专业名称列表
     */
    List<String> getJuniorNameList(String juniorName);

    /**
     * 查询本科专业名称列表（用于自动补全）
     *
     * @param majorName 本科专业名称
     * @return 本科专业名称列表
     */
    List<String> getMajorNameList(String majorName);

    /**
     * 查询专科专业候选（代码+名称，用于表单联动回填代码）
     *
     * @param keyword 专业名称/代码关键字
     * @param year    年份，同名跨年换国标码时按年份取码；为空取最近年度
     * @return 候选列表，元素含 code / name
     */
    List<Map<String, Object>> getJuniorOptions(String keyword, Integer year);

    /**
     * 查询本科专业候选（代码+名称，用于表单联动回填代码）
     *
     * @param keyword 专业名称/代码关键字
     * @param year    年份，同名跨年换国标码时按年份取码；为空取最近年度
     * @return 候选列表，元素含 code / name
     */
    List<Map<String, Object>> getMajorOptions(String keyword, Integer year);

    /**
     * 按唯一键 (year, juniorCode, majorCode) 查重，与库上唯一索引 uk_jmm_year_junior_major 同口径
     *
     * @param year       年份
     * @param juniorCode 专科专业代码
     * @param majorCode  本科专业代码
     * @param excludeId  编辑时排除自身，新增传 null
     * @return 重复的记录，无重复返回 null
     */
    EnrollmentJuniorMajorMappingEntity findDuplicate(Integer year, String juniorCode, String majorCode, Long excludeId);

    /**
     * 查询专科专业可报考的本科专业详情（包含考试科目和省控分数线）
     *
     * @param juniorName 专科专业名称
     * @return 专业对照详情
     */
    JuniorMajorMappingResp getJuniorMajorMappingDetail(String juniorName);

    /**
     * 查询专业的历年省控分数线（用于折线图）
     *
     * @param majorCode 专业代码
     * @return 历年分数线列表
     */
    List<Map<String, Object>> getScoreLineChart(String majorCode);

    /**
     * 专科专业→可报考本科专业筛选（门户「XXXX年河南普通专升本报考专业筛选」页），一次请求返回整页数据：
     * 报考年度的招生院校数（公办/民办）与院校明细、上一年度同比、专业代号、考试科目、上一年度省控线
     *
     * @param juniorName    专科专业名称（必填）
     * @param year          报考年度，为空取对照表最大年度；该专业当年无对照数据时降级到其最近年度
     * @param scoreLineYear 省控线年度，为空取 year-1
     * @param examSubject   按专业基础考试科目筛选（如 高等数学），可选
     * @param schoolType    按院校性质筛选（public/private/unknown，只保留含该类院校的专业），可选
     * @return 筛选结果
     */
    GetJuniorMajorFilterResp getJuniorMajorFilterList(String juniorName, Integer year, Integer scoreLineYear,
                                                      String examSubject, String schoolType);
}
