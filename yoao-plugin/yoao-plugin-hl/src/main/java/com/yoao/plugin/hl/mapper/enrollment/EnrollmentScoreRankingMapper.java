package com.yoao.plugin.hl.mapper.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentScoreRankingImportRow;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentScoreRankingEntity;
import com.yoao.plugin.hl.vo.enrollment.RankingBoardRow;
import com.yoao.plugin.hl.vo.enrollment.ScoreRankingResultResp;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 一分一段排名 Mapper 接口
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
public interface EnrollmentScoreRankingMapper extends YoaoBaseMapper<EnrollmentScoreRankingEntity> {

    /**
     * 分页查询一分一段排名列表
     *
     * @param page   分页参数
     * @param params 查询条件
     * @return 分页结果
     */
    IPage<EnrollmentScoreRankingEntity> getScoreRankingPage(@Param("page") IPage<EnrollmentScoreRankingEntity> page,
                                                             @Param("params") Map<String, Object> params);

    /**
     * 查询指定分数的排名信息
     *
     * @param majorCode 专业代码
     * @param year      年份
     * @param score     分数
     * @return 排名信息
     */
    EnrollmentScoreRankingEntity getRankingByScore(@Param("majorCode") String majorCode,
                                                    @Param("year") Integer year,
                                                    @Param("score") Integer score);

    /**
     * 查比指定分数高的最近一档排名（该分数没人正好考上时用它往前推位次）
     *
     * @param majorCode 专业代码
     * @param year      年份
     * @param score     考生分数
     * @return 高一档的排名信息
     */
    EnrollmentScoreRankingEntity getNearestHigherRanking(@Param("majorCode") String majorCode,
                                                          @Param("year") Integer year,
                                                          @Param("score") Integer score);

    /**
     * 查询专业的一分一段统计表
     *
     * @param majorCode 专业代码
     * @param year      年份
     * @return 一分一段统计表
     */
    List<EnrollmentScoreRankingEntity> getScoreRankingTable(@Param("majorCode") String majorCode,
                                                             @Param("year") Integer year);

    /**
     * 查询可报考的院校列表（录取分数低于考生分数的院校）
     *
     * @param majorCode 专业代码
     * @param year      年份
     * @param score     考生分数
     * @return 可报考的院校列表
     */
    List<ScoreRankingResultResp.SchoolAdmissionInfo> getAvailableSchools(@Param("majorCode") String majorCode,
                                                                          @Param("year") Integer year,
                                                                          @Param("score") Integer score);

    /**
     * 查询专业名称列表（用于自动补全）
     *
     * @param majorName 专业名称
     * @return 专业名称列表
     */
    List<String> getMajorNameList(@Param("majorName") String majorName);

    /**
     * 根据专业名反查招考类别码（页面只给名称输入框，需要先落成码）
     *
     * @param majorName 专业名称
     * @param year      限定年度，可为空
     * @return 招考类别码
     */
    String getRankingMajorCode(@Param("majorName") String majorName, @Param("year") Integer year);

    /**
     * 查询该专业有分数段数据的年度（年度下拉框）
     *
     * @param majorCode 招考类别码
     * @param majorName 专业名称
     * @return 年度列表，倒序
     */
    List<Integer> getRankingYears(@Param("majorCode") String majorCode, @Param("majorName") String majorName);

    /**
     * 查询某年度某招考类别码的全部分数段
     *
     * @param majorCode 招考类别码
     * @param year      年度
     * @return 分数段列表，按分数降序
     */
    List<RankingBoardRow.SegmentRow> getRankingSegments(@Param("majorCode") String majorCode,
                                                        @Param("year") Integer year);

    /**
     * 查询同一招考类别码下的全部专业名称（用于「本专业存在多个名称」提示）
     *
     * @param majorCode 招考类别码
     * @param year      年度
     * @return 专业名称列表
     */
    List<String> getRelatedMajorNames(@Param("majorCode") String majorCode, @Param("year") Integer year);

    /**
     * 汇总招生计划（普通计划 + 建档立卡计划），用于算公办 / 民办 / 计划外的分数边界
     *
     * @param majorNames 专业名称集合
     * @param year       年度
     * @return 按院校性质的计划汇总
     */
    List<RankingBoardRow.PlanSummaryRow> getPlanSummary(@Param("majorNames") List<String> majorNames,
                                                        @Param("year") Integer year);

    /**
     * 查询院校录取分数（「超此分可上」列）
     *
     * @param majorNames 专业名称集合
     * @param majorCode  招考类别码
     * @param year       年度
     * @return 院校录取分数行
     */
    List<RankingBoardRow.AdmissionScoreRow> getAdmissionScores(@Param("majorNames") List<String> majorNames,
                                                               @Param("majorCode") String majorCode,
                                                               @Param("year") Integer year);

    /**
     * 导入时批量 upsert：按 (本科专业代码, 年度, 分数) 唯一键覆盖，重复导入幂等
     *
     * @param list     待写入的排名行
     * @param operator 操作人ID
     * @return 影响行数
     */
    int upsertImportBatch(@Param("list") List<EnrollmentScoreRankingEntity> list,
                          @Param("operator") Long operator);

    /**
     * 查某年度已存在的业务键（用于区分本次是新增还是更新）
     *
     * @param year 年度
     * @return 「专业代码|年度|分数」集合
     */
    List<String> selectKeysByYear(@Param("year") Integer year);

    /**
     * 取上一年度数据作为模板底稿；目标年度之前没有数据时退回最新年度
     *
     * @param year 目标导入年度
     * @return 模板行
     */
    List<EnrollmentScoreRankingImportRow> selectTemplateRows(@Param("year") Integer year);
}
