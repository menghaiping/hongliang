package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.yoao.plugin.hl.dto.enrollment.GetJuniorHeatBoardReq;
import com.yoao.plugin.hl.dto.enrollment.GetMajorCompetitionHeatPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentMajorCompetitionHeatEntity;
import com.yoao.plugin.hl.vo.enrollment.GetJuniorHeatBoardResp;
import com.yoao.plugin.hl.vo.enrollment.GetMajorCompetitionHeatPageResp;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 专业竞争热度 Service 接口
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
public interface IEnrollmentMajorCompetitionHeatService extends IService<EnrollmentMajorCompetitionHeatEntity> {

    /**
     * 分页查询专业竞争热度列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    IPage<GetMajorCompetitionHeatPageResp> getMajorCompetitionHeatPage(GetMajorCompetitionHeatPageReq req);

    /**
     * 查询专业的竞争热度详情
     *
     * @param majorCode 本科专业代码
     * @param year      年份
     * @return 竞争热度详情
     */
    EnrollmentMajorCompetitionHeatEntity getCompetitionHeatDetail(String majorCode, Integer year);

    /**
     * 查询竞争热度等级分布统计
     *
     * @param year 年份
     * @return 等级分布统计
     */
    List<Map<String, Object>> getHeatLevelDistribution(Integer year);

    /**
     * 查询专业名称列表（用于自动补全）
     *
     * @param majorName 专业名称
     * @return 专业名称列表
     */
    List<String> getMajorNameList(String majorName);

    /**
     * 查询Top N热门专业
     *
     * @param year  年份
     * @param limit 数量限制
     * @return 热门专业列表
     */
    List<EnrollmentMajorCompetitionHeatEntity> getTopHotMajors(Integer year, Integer limit);

    /**
     * 查询专业竞争热度统计
     *
     * @param req 查询请求
     * @return 统计结果
     */
    Map<String, Object> getCompetitionHeatStatistics(GetMajorCompetitionHeatPageReq req);

    /**
     * 专科专业名自动补全（门户页输入的是专科专业，不是本科专业）
     *
     * @param juniorName 专科专业名称（模糊）
     * @return 专科专业名列表，最多 20 条
     */
    List<String> getJuniorNameList(String juniorName);

    /**
     * 专科专业竞争热度看板：一次返回「对照专业关注热度」与「对照专业招生计划」两张图的数据
     *
     * @param req 查询请求（专科专业名 + 时间窗 + 可选计划年度）
     * @return 看板数据
     */
    GetJuniorHeatBoardResp getJuniorHeatBoard(GetJuniorHeatBoardReq req);
}
