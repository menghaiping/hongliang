package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.yoao.plugin.hl.dto.enrollment.GetScoreRankingPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentScoreRankingEntity;
import com.yoao.plugin.hl.vo.enrollment.GetRankingBoardResp;
import com.yoao.plugin.hl.vo.enrollment.ScoreRankingResultResp;

import java.util.List;

/**
 * <p>
 * 一分一段排名 Service 接口
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
public interface IEnrollmentScoreRankingService extends IService<EnrollmentScoreRankingEntity> {

    /**
     * 分页查询一分一段排名列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    IPage<EnrollmentScoreRankingEntity> getScoreRankingPage(GetScoreRankingPageReq req);

    /**
     * 查询考生分数排名及可报考院校
     *
     * @param majorCode 专业代码
     * @param year      年份
     * @param score     考生分数
     * @return 排名结果
     */
    ScoreRankingResultResp getScoreRankingResult(String majorCode, Integer year, Integer score);

    /**
     * 查询专业的一分一段统计表
     *
     * @param majorCode 专业代码
     * @param year      年份
     * @return 一分一段统计表
     */
    List<EnrollmentScoreRankingEntity> getScoreRankingTable(String majorCode, Integer year);

    /**
     * 查询专业名称列表（用于自动补全）
     *
     * @param majorName 专业名称
     * @return 专业名称列表
     */
    List<String> getMajorNameList(String majorName);

    /**
     * 查询一分一段排名表（门户页面整页数据：计划范围 + 分数段 + 超此分可上院校）
     *
     * @param majorName 专业名称（页面输入框）
     * @param majorCode 招考类别码（可选，传入则优先）
     * @param year      年度（可选，默认该专业最新有分段数据的年度）
     * @return 一分一段排名表
     */
    GetRankingBoardResp getRankingBoard(String majorName, String majorCode, Integer year);
}
