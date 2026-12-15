package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.yoao.plugin.hl.dto.enrollment.GetScoreLinePageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentScoreLineEntity;
import com.yoao.plugin.hl.vo.enrollment.GetScoreLinePageResp;
import com.yoao.plugin.hl.vo.enrollment.GetScoreLineTrendResp;
import com.yoao.plugin.hl.vo.enrollment.ScoreLineChartResp;

import java.util.List;

/**
 * <p>
 * 省控分数线 Service 接口
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
public interface IEnrollmentScoreLineService extends IService<EnrollmentScoreLineEntity> {

    /**
     * 分页查询省控分数线列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    IPage<GetScoreLinePageResp> getScoreLinePage(GetScoreLinePageReq req);

    /**
     * 查询专业的历年省控分数线（用于折线图）
     *
     * @param majorCode 专业代码
     * @return 折线图数据
     */
    ScoreLineChartResp getScoreLineChart(String majorCode);

    /**
     * 查询专业名称列表（用于自动补全）
     *
     * @param majorName 专业名称
     * @param baseName  是否只返回基名（剥掉「（含XXX）」括注，与趋势查询同口径）
     * @return 专业名称列表
     */
    List<String> getMajorNameList(String majorName, Boolean baseName);

    /**
     * 按专业名查询逐年省控线（门户页「省控最低录取分数线查询」）
     *
     * @param majorName 专业名称（可为完整名、基名或不完整关键词）
     * @return 逐年趋势 + 命中名称 + 热度
     */
    GetScoreLineTrendResp getTrendByMajorName(String majorName);

    /**
     * 查询专业的累计被查询人次（跨年度汇总）
     *
     * @param majorName 专业名称
     * @return 人次，无记录时为 0
     */
    Integer getMajorHeat(String majorName);
}
