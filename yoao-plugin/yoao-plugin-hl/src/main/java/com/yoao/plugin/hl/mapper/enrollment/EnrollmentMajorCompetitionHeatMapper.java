package com.yoao.plugin.hl.mapper.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentMajorCompetitionHeatEntity;
import com.yoao.plugin.hl.vo.enrollment.JuniorMajorHeatRow;
import com.yoao.plugin.hl.vo.enrollment.JuniorMajorPlanRow;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 专业竞争热度 Mapper 接口
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
public interface EnrollmentMajorCompetitionHeatMapper extends YoaoBaseMapper<EnrollmentMajorCompetitionHeatEntity> {

    /**
     * 分页查询专业竞争热度列表
     *
     * @param page   分页参数
     * @param params 查询条件
     * @return 分页结果
     */
    IPage<EnrollmentMajorCompetitionHeatEntity> getMajorCompetitionHeatPage(@Param("page") IPage<EnrollmentMajorCompetitionHeatEntity> page,
                                                                             @Param("params") Map<String, Object> params);

    /**
     * 查询专业的竞争热度详情
     *
     * @param majorCode 本科专业代码
     * @param year      年份
     * @return 竞争热度详情
     */
    EnrollmentMajorCompetitionHeatEntity getCompetitionHeatDetail(@Param("majorCode") String majorCode,
                                                                    @Param("year") Integer year);

    /**
     * 查询竞争热度等级分布统计
     *
     * @param year 年份
     * @return 等级分布统计
     */
    List<Map<String, Object>> getHeatLevelDistribution(@Param("year") Integer year);

    /**
     * 查询专业名称列表（用于自动补全）
     *
     * @param majorName 专业名称
     * @return 专业名称列表
     */
    List<String> getMajorNameList(@Param("majorName") String majorName);

    /**
     * 查询Top N热门专业
     *
     * @param year  年份
     * @param limit 数量限制
     * @return 热门专业列表
     */
    List<EnrollmentMajorCompetitionHeatEntity> getTopHotMajors(@Param("year") Integer year,
                                                                 @Param("limit") Integer limit);

    /**
     * 查询专业竞争热度统计
     *
     * @param params 查询条件
     * @return 统计结果
     */
    Map<String, Object> getCompetitionHeatStatistics(@Param("params") Map<String, Object> params);

    /**
     * 专科「对照表」查询人次 +1（对标参考站「该专业的对照表已经被 N 人次查询过」）。
     * 粒度是 (year, junior_code)，major_code 为空的行即专科级热度行；
     * 返回 0 表示该行还不存在，调用方需接着走 {@link #insertJuniorAttentionRow}。
     *
     * @param year       年份
     * @param juniorCode 专科专业代码
     * @return 被更新的行数（0 或 1）
     */
    int increaseJuniorAttention(@Param("year") Integer year, @Param("juniorCode") String juniorCode);

    /**
     * 初始化一条专科级热度行（attention_count 从 1 开始）
     *
     * @param year       年份
     * @param juniorCode 专科专业代码
     * @param juniorName 专科专业名称
     * @return 插入行数
     */
    int insertJuniorAttentionRow(@Param("year") Integer year,
                                 @Param("juniorCode") String juniorCode,
                                 @Param("juniorName") String juniorName);

    /*
     * 本科专业查询人次不再存在本表：统一由 EnrollmentMajorAttentionDailyMapper
     * （日明细表 enrollment_major_attention_daily）计数，本表只留人工统计口径与专科级/对照级计数。
     * 读取走 EnrollmentMajorAttentionRecorder#getAttentionByYear / getAttentionTotal。
     */

    /**
     * 专科专业名自动补全（数据来自专科→本科对照表）
     *
     * @param juniorName 专科专业名称（模糊）
     * @return 专科专业名列表，最多 20 条
     */
    List<String> getJuniorNameList(@Param("juniorName") String juniorName);

    /**
     * 对照表最新年度（页面底部「对照数据源于 XXXX 年」取它）
     *
     * @return 年度，表为空时为 null
     */
    Integer getLatestMappingYear();

    /**
     * 图1：该专科专业对照的本科专业 + 时间窗内关注热度
     *
     * @param juniorName  专科专业名（精确）
     * @param mappingYear 对照表年度
     * @param startDate   时间窗起（含）
     * @param endDate     时间窗止（含）
     * @return 按热度降序的对照专业，没有采样数据时 attentionCount 为 0
     */
    List<JuniorMajorHeatRow> getJuniorMajorHeat(@Param("juniorName") String juniorName,
                                                @Param("mappingYear") Integer mappingYear,
                                                @Param("startDate") LocalDate startDate,
                                                @Param("endDate") LocalDate endDate);

    /**
     * 图1 页头：时间窗内实际采样起止与样本容量
     *
     * @param startDate 时间窗起（含）
     * @param endDate   时间窗止（含）
     * @return 键为 startDate / endDate / sampleCount
     */
    Map<String, Object> getAttentionCollect(@Param("startDate") LocalDate startDate,
                                             @Param("endDate") LocalDate endDate);

    /**
     * 招生计划表最新年度（页面「计划年度」回显它）
     *
     * @return 年度，表为空时为 null
     */
    Integer getLatestPlanYear();

    /**
     * 图2：该专科专业对照的本科专业 + 指定年度招生计划（公办 / 民办分开）
     *
     * @param juniorName  专科专业名（精确）
     * @param mappingYear 对照表年度
     * @param planYear    招生计划年度
     * @return 按计划合计降序的对照专业
     */
    List<JuniorMajorPlanRow> getJuniorMajorPlan(@Param("juniorName") String juniorName,
                                                @Param("mappingYear") Integer mappingYear,
                                                @Param("planYear") Integer planYear);
}
