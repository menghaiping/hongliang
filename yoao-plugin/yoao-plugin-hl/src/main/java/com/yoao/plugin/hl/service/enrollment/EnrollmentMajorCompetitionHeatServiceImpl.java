package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.plugin.hl.dto.enrollment.GetJuniorHeatBoardReq;
import com.yoao.plugin.hl.dto.enrollment.GetMajorCompetitionHeatPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentMajorCompetitionHeatEntity;
import com.yoao.plugin.hl.mapper.enrollment.EnrollmentMajorCompetitionHeatMapper;
import com.yoao.plugin.hl.vo.enrollment.GetJuniorHeatBoardResp;
import com.yoao.plugin.hl.vo.enrollment.GetMajorCompetitionHeatPageResp;
import com.yoao.plugin.hl.vo.enrollment.JuniorMajorHeatRow;
import com.yoao.plugin.hl.vo.enrollment.JuniorMajorPlanRow;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 专业竞争热度 Service 实现类
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Service
@Slf4j
public class EnrollmentMajorCompetitionHeatServiceImpl extends ServiceImpl<EnrollmentMajorCompetitionHeatMapper, EnrollmentMajorCompetitionHeatEntity> implements IEnrollmentMajorCompetitionHeatService {

    /** 热度时间窗：最近 1 周（含今天共 7 天） */
    private static final String RANGE_WEEK = "week";

    /** 热度时间窗：最近 1 月 */
    private static final String RANGE_MONTH = "month";

    /** 热度时间窗：最近 3 月 */
    private static final String RANGE_QUARTER = "quarter";

    /**
     * 分页查询专业竞争热度列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    @Override
    public IPage<GetMajorCompetitionHeatPageResp> getMajorCompetitionHeatPage(GetMajorCompetitionHeatPageReq req) {
        IPage<EnrollmentMajorCompetitionHeatEntity> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = buildQueryParams(req);

        IPage<EnrollmentMajorCompetitionHeatEntity> result = baseMapper.getMajorCompetitionHeatPage(page, params);

        if (CollectionUtils.isNotEmpty(result.getRecords())) {
            return result.convert(e -> CopierCopyUtils.convertTo(e, GetMajorCompetitionHeatPageResp.class));
        }
        return result.convert(e -> CopierCopyUtils.convertTo(e, GetMajorCompetitionHeatPageResp.class));
    }

    /**
     * 查询专业的竞争热度详情
     *
     * @param majorCode 本科专业代码
     * @param year      年份
     * @return 竞争热度详情
     */
    @Override
    public EnrollmentMajorCompetitionHeatEntity getCompetitionHeatDetail(String majorCode, Integer year) {
        return baseMapper.getCompetitionHeatDetail(majorCode, year);
    }

    /**
     * 查询竞争热度等级分布统计
     *
     * @param year 年份
     * @return 等级分布统计
     */
    @Override
    public List<Map<String, Object>> getHeatLevelDistribution(Integer year) {
        return baseMapper.getHeatLevelDistribution(year);
    }

    /**
     * 查询专业名称列表（用于自动补全）
     *
     * @param majorName 专业名称
     * @return 专业名称列表
     */
    @Override
    public List<String> getMajorNameList(String majorName) {
        return baseMapper.getMajorNameList(majorName);
    }

    /**
     * 查询Top N热门专业
     *
     * @param year  年份
     * @param limit 数量限制
     * @return 热门专业列表
     */
    @Override
    public List<EnrollmentMajorCompetitionHeatEntity> getTopHotMajors(Integer year, Integer limit) {
        return baseMapper.getTopHotMajors(year, limit);
    }

    /**
     * 查询专业竞争热度统计
     *
     * @param req 查询请求
     * @return 统计结果
     */
    @Override
    public Map<String, Object> getCompetitionHeatStatistics(GetMajorCompetitionHeatPageReq req) {
        Map<String, Object> params = buildQueryParams(req);
        return baseMapper.getCompetitionHeatStatistics(params);
    }

    /**
     * 专科专业名自动补全
     *
     * @param juniorName 专科专业名称（模糊）
     * @return 专科专业名列表
     */
    @Override
    public List<String> getJuniorNameList(String juniorName) {
        return baseMapper.getJuniorNameList(StringUtils.trimToNull(juniorName));
    }

    /**
     * 专科专业竞争热度看板：一次请求返回「对照专业关注热度」与「对照专业招生计划」两张图的数据。
     * <p>
     * 口径说明：
     * <ul>
     *   <li>对照专业清单取对照表（enrollment_junior_major_mapping）最新年度，与是否有采样数据无关；</li>
     *   <li>热度按日采样表在时间窗内累加，采集起止 / 样本容量取同期汇总行，无采样时为 0 与 null；</li>
     *   <li>招生计划取计划表最新年度（或请求指定年度），不区分 plan_type，与计划页「合计」一致。</li>
     * </ul>
     *
     * @param req 查询请求
     * @return 看板数据
     */
    @Override
    public GetJuniorHeatBoardResp getJuniorHeatBoard(GetJuniorHeatBoardReq req) {
        GetJuniorHeatBoardResp resp = new GetJuniorHeatBoardResp();
        resp.setHeatList(new ArrayList<>());
        resp.setPlanList(new ArrayList<>());
        resp.setHasHeatData(false);
        resp.setHasData(false);
        resp.setSampleCount(0);

        String juniorName = req == null ? null : StringUtils.trimToNull(req.getJuniorName());
        if (juniorName == null) {
            return resp;
        }
        resp.setJuniorName(juniorName);

        // 对照专业清单与年度取自对照表；表空则两张图都无从画起
        Integer mappingYear = baseMapper.getLatestMappingYear();
        resp.setMappingYear(mappingYear);
        if (mappingYear == null) {
            return resp;
        }

        // 时间窗以今天为结束日：week 含今天共 7 天，month / quarter 按日历月回推
        String rangeType = resolveRangeType(req.getRange());
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = calcRangeStart(rangeType, endDate);
        resp.setRangeType(rangeType);
        resp.setRangeStartDate(startDate.toString());
        resp.setRangeEndDate(endDate.toString());

        // 图1：对照专业 + 时间窗内关注热度（没有采样数据的专业也会出现，值为 0）
        List<JuniorMajorHeatRow> heatRows = baseMapper.getJuniorMajorHeat(juniorName, mappingYear, startDate, endDate);
        int attentionTotal = 0;
        if (CollectionUtils.isNotEmpty(heatRows)) {
            List<GetJuniorHeatBoardResp.HeatItem> heatList = new ArrayList<>(heatRows.size());
            for (JuniorMajorHeatRow row : heatRows) {
                GetJuniorHeatBoardResp.HeatItem item = CopierCopyUtils.convertTo(row, GetJuniorHeatBoardResp.HeatItem.class);
                item.setAttentionCount(asInt(row.getAttentionCount()));
                attentionTotal += item.getAttentionCount();
                heatList.add(item);
            }
            resp.setHeatList(heatList);
            resp.setHasData(true);
        }

        // 图1 页头：窗口内实际采集起止与样本容量（无采样记录时起止为 null、样本为 0）
        Map<String, Object> collect = baseMapper.getAttentionCollect(startDate, endDate);
        if (collect != null) {
            resp.setCollectStartDate(asString(collect.get("startDate")));
            resp.setCollectEndDate(asString(collect.get("endDate")));
            resp.setSampleCount(asInt(collect.get("sampleCount")));
        }
        resp.setHasHeatData(StringUtils.isNotBlank(resp.getCollectStartDate()) || attentionTotal > 0);

        // 图2：对照专业 + 指定年度招生计划（公办 / 民办分开），年度不指定则回落到计划表最新年度
        Integer planYear = req.getPlanYear() != null ? req.getPlanYear() : baseMapper.getLatestPlanYear();
        resp.setPlanYear(planYear);
        if (planYear != null) {
            List<JuniorMajorPlanRow> planRows = baseMapper.getJuniorMajorPlan(juniorName, mappingYear, planYear);
            if (CollectionUtils.isNotEmpty(planRows)) {
                List<GetJuniorHeatBoardResp.PlanItem> planList = new ArrayList<>(planRows.size());
                for (JuniorMajorPlanRow row : planRows) {
                    GetJuniorHeatBoardResp.PlanItem item = CopierCopyUtils.convertTo(row, GetJuniorHeatBoardResp.PlanItem.class);
                    item.setPublicPlan(asInt(row.getPublicPlan()));
                    item.setPrivatePlan(asInt(row.getPrivatePlan()));
                    item.setTotalPlan(asInt(row.getTotalPlan()));
                    planList.add(item);
                }
                resp.setPlanList(planList);
                resp.setHasData(true);
            }
        }

        return resp;
    }

    /**
     * 归一热度时间窗类型，非法值按默认「最近 1 周」处理
     *
     * @param range 请求传入的时间窗
     * @return week / month / quarter
     */
    private String resolveRangeType(String range) {
        String normalized = StringUtils.lowerCase(StringUtils.trimToNull(range));
        if (RANGE_MONTH.equals(normalized) || RANGE_QUARTER.equals(normalized)) {
            return normalized;
        }
        return RANGE_WEEK;
    }

    /**
     * 计算时间窗起始日（含）
     *
     * @param rangeType week / month / quarter
     * @param endDate   时间窗结束日
     * @return 起始日
     */
    private LocalDate calcRangeStart(String rangeType, LocalDate endDate) {
        if (RANGE_MONTH.equals(rangeType)) {
            return endDate.minusMonths(1);
        }
        if (RANGE_QUARTER.equals(rangeType)) {
            return endDate.minusMonths(3);
        }
        // 含今天共 7 天
        return endDate.minusDays(6);
    }

    /**
     * 安全取字符串（汇总查询返回的 Map 值可能是各种类型）
     *
     * @param value 原始值
     * @return 字符串，空值返回 null
     */
    private String asString(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value).trim();
        return text.isEmpty() ? null : text;
    }

    /**
     * 安全取整型（空值按 0 处理，前端图表不出现 null）
     *
     * @param value 原始值
     * @return 整型值
     */
    private int asInt(Object value) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value == null) {
            return 0;
        }
        try {
            return Integer.parseInt(String.valueOf(value).trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * 构建查询参数
     *
     * @param req 查询请求
     * @return 查询参数Map
     */
    private Map<String, Object> buildQueryParams(GetMajorCompetitionHeatPageReq req) {
        Map<String, Object> params = new HashMap<>();

        if (req.getYear() != null) {
            params.put("year", req.getYear());
        }
        if (StringUtils.isNotBlank(req.getMajorName())) {
            params.put("majorName", req.getMajorName());
        }
        if (StringUtils.isNotBlank(req.getJuniorName())) {
            params.put("juniorName", req.getJuniorName());
        }
        if (req.getHeatLevel() != null) {
            params.put("heatLevel", req.getHeatLevel());
        }
        if (StringUtils.isNotBlank(req.getSortBy())) {
            params.put("sortBy", req.getSortBy());
        }

        return params;
    }
}
