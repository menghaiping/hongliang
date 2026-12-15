package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yoao.boot.exception.BizException;
import com.yoao.plugin.hl.dto.enrollment.GetEnrollmentSchoolMajorPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentMajorPlanEntity;
import com.yoao.plugin.hl.mapper.enrollment.EnrollmentMajorPlanMapper;
import com.yoao.plugin.hl.util.EnrollmentMajorNameUtils;
import com.yoao.plugin.hl.vo.enrollment.EnrollmentSchoolMajorSummaryVO;
import com.yoao.plugin.hl.vo.enrollment.GetEnrollmentMajorPlanPageResp;
import com.yoao.plugin.hl.vo.enrollment.GetEnrollmentSchoolMajorPlanRowResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 分专业招生计划 Service 实现类
 * </p>
 *
 * @author system
 * @since 2026-11-01
 */
@Service
@Slf4j
public class EnrollmentMajorPlanServiceImpl extends ServiceImpl<EnrollmentMajorPlanMapper, EnrollmentMajorPlanEntity> implements IEnrollmentMajorPlanService {

    /** 计划类型 → 门户页展示名，与页面列「普通计划 / 退役大学生士兵 / 建档立卡」对齐 */
    private static final Map<String, String> PLAN_TYPE_NAMES = Map.of(
            "normal", "普通计划",
            "veteran", "退役大学生士兵",
            "poverty", "建档立卡");

    @Autowired
    private EnrollmentMajorAttentionRecorder attentionRecorder;

    /**
     * 分页查询招生计划明细（后台管理用）
     *
     * @param req 查询请求
     * @return 明细分页结果
     */
    @Override
    public IPage<EnrollmentMajorPlanEntity> getPlanPage(GetEnrollmentSchoolMajorPageReq req) {
        IPage<EnrollmentMajorPlanEntity> page = new Page<>(req.getPageNum(), req.getPageSize());
        return baseMapper.getPlanPage(page, buildQueryParams(req));
    }

    /**
     * 分页查询招生计划（门户用）
     *
     * @param req 查询请求
     * @return 招生计划分页结果
     */
    @Override
    public IPage<GetEnrollmentMajorPlanPageResp> getMajorPlanPage(GetEnrollmentSchoolMajorPageReq req) {
        IPage<GetEnrollmentMajorPlanPageResp> page = new Page<>(req.getPageNum(), req.getPageSize());
        return baseMapper.getMajorPlanPage(page, buildQueryParams(req));
    }

    /**
     * 分页查询院校招生计划明细（门户页「院校招生计划查询」）
     *
     * @param req 查询请求
     * @return 一行 = 专业类别 × 计划类型的明细
     */
    @Override
    public IPage<GetEnrollmentSchoolMajorPlanRowResp> getSchoolPlanPage(GetEnrollmentSchoolMajorPageReq req) {
        IPage<GetEnrollmentSchoolMajorPlanRowResp> page = new Page<>(req.getPageNum(), req.getPageSize());
        IPage<GetEnrollmentSchoolMajorPlanRowResp> result = baseMapper.getSchoolPlanPage(page, buildQueryParams(req));
        // 计划类型展示名在 Java 侧补，避免为一行字面量在 SQL 里堆 CASE
        result.getRecords().forEach(row -> row.setPlanTypeName(
                PLAN_TYPE_NAMES.getOrDefault(row.getPlanType(), row.getPlanType())));
        return result;
    }

    /**
     * 分页查询专业招生计划明细（门户页「专业招生计划查询」）
     * <p>
     * 与 getMajorPlanPage 的差别：不把三类计划合并成三列，而是按 plan_type 展开成多行，
     * 页面就能直接渲染「商丘学院 39人 / 商丘学院【建档立卡】1人」。
     * 本接口是门户页的「查询」动作，专业热度计数挂在这里（汇总/热度读取接口不计，避免一次查询算多次）。
     *
     * @param req 查询请求
     * @return 一行 = 院校 × 计划类型的明细
     */
    @Override
    public IPage<GetEnrollmentSchoolMajorPlanRowResp> getMajorPlanRows(GetEnrollmentSchoolMajorPageReq req) {
        IPage<GetEnrollmentSchoolMajorPlanRowResp> page = new Page<>(req.getPageNum(), req.getPageSize());
        IPage<GetEnrollmentSchoolMajorPlanRowResp> result = baseMapper.getMajorPlanRows(page, buildQueryParams(req));
        List<GetEnrollmentSchoolMajorPlanRowResp> records = result.getRecords();
        // 计划类型展示名在 Java 侧补，避免为一行字面量在 SQL 里堆 CASE
        records.forEach(row -> row.setPlanTypeName(
                PLAN_TYPE_NAMES.getOrDefault(row.getPlanType(), row.getPlanType())));
        if (StringUtils.isNotBlank(req.getMajorName())) {
            recordMajorAttentionAsync(resolveYear(req.getYear(), records), req.getMajorName(), records);
        }
        return result;
    }

    /**
     * 查询本科专业的累计被查询人次（热度）
     *
     * @param year      招生年度
     * @param majorName 专业名称
     * @return 累计人次，无记录或参数不全时为 0
     */
    @Override
    public Integer getMajorHeat(Integer year, String majorName) {
        // 计数已迁到日采样表（enrollment_major_attention_daily），按招生年度聚合
        return attentionRecorder.getAttentionByYear(year, majorName);
    }

    /**
     * 查询招生计划汇总统计
     *
     * @param req 查询请求
     * @return 汇总统计结果
     */
    @Override
    public EnrollmentSchoolMajorSummaryVO getMajorPlanSummary(GetEnrollmentSchoolMajorPageReq req) {
        return baseMapper.getMajorPlanSummary(buildQueryParams(req));
    }

    /**
     * 查询院校分布统计
     *
     * @param req 查询请求
     * @return 院校分布统计结果
     */
    @Override
    public List<Map<String, Object>> getMajorPlanDistribution(GetEnrollmentSchoolMajorPageReq req) {
        return baseMapper.getMajorPlanDistribution(buildQueryParams(req));
    }

    /**
     * 查询学费区间统计
     *
     * @param req 查询请求
     * @return 学费区间统计结果
     */
    @Override
    public Map<String, Object> getMajorPlanTuitionRange(GetEnrollmentSchoolMajorPageReq req) {
        return baseMapper.getMajorPlanTuitionRange(buildQueryParams(req));
    }

    /**
     * 查询专业名称列表（用于自动补全，已剥离学制括注）
     *
     * @param majorName 专业名称
     * @param year      招生年度，为空时不限年度
     * @return 专业名称列表
     */
    @Override
    public List<String> getMajorNameList(String majorName, Integer year) {
        return baseMapper.getPlanMajorNameList(majorName, year);
    }

    /**
     * 查询院校名称列表（用于自动补全）
     *
     * @param schoolName 院校名称
     * @param year       招生年度，为空时不限年度
     * @return 院校名称列表
     */
    @Override
    public List<String> getSchoolNameList(String schoolName, Integer year) {
        return baseMapper.getPlanSchoolNameList(schoolName, year);
    }

    /**
     * 查询已有招生计划数据的年度
     *
     * @return 年度列表（倒序）
     */
    @Override
    public List<Integer> getYearList() {
        return baseMapper.getPlanYearList();
    }

    /**
     * 人工新增/修改招生计划，并标记为人工编辑，避免重跑 ETL 时被覆盖
     *
     * @param entity 招生计划
     * @return 是否保存成功
     */
    @Override
    public boolean saveOrUpdateByManual(EnrollmentMajorPlanEntity entity) {
        if (entity.getDataYear() == null || StringUtils.isBlank(entity.getSchoolName())
                || StringUtils.isBlank(entity.getExamCategoryCode())) {
            throw new BizException("招生年度、院校名称、考试专业类别代号不能为空");
        }
        // 与唯一索引 uk_major_plan_year_school_category 保持一致：年度 × 招生院校代号 × 类别代号
        long duplicated = count(Wrappers.<EnrollmentMajorPlanEntity>lambdaQuery()
                .eq(EnrollmentMajorPlanEntity::getDataYear, entity.getDataYear())
                .eq(EnrollmentMajorPlanEntity::getRecruitCode, entity.getRecruitCode())
                .eq(EnrollmentMajorPlanEntity::getExamCategoryCode, entity.getExamCategoryCode())
                .ne(entity.getId() != null, EnrollmentMajorPlanEntity::getId, entity.getId()));
        if (duplicated > 0) {
            throw new BizException(String.format("该年度已存在院校代号 %s 专业类别 %s 的招生计划，请直接修改",
                    entity.getRecruitCode(), entity.getExamCategoryCode()));
        }
        entity.setIsManualEdited(1);
        return saveOrUpdate(entity);
    }

    /**
     * 解析本次计数的年度：优先用请求传入的年度，未传则取结果行上的年度
     * （页面年度下拉必传，兼容旧调用方式）
     *
     * @param year    请求传入的年度
     * @param records 本次查询结果
     * @return 计数年度，无法确定时返回 null
     */
    private Integer resolveYear(Integer year, List<GetEnrollmentSchoolMajorPlanRowResp> records) {
        if (year != null) {
            return year;
        }
        return CollectionUtils.isEmpty(records) ? null : records.get(0).getYear();
    }

    /**
     * 把本次查询命中的本科专业计入热度表的 attention_count。
     * 只给「查询词 = 专业名」的精确命中计数，避免一次模糊查询（如只输「中医」）给十几个专业各 +1；
     * 异步执行不阻断查询主链路，失败只记日志。
     *
     * @param year    招生年度
     * @param keyword 用户输入的专业名称
     * @param records 本次查询结果
     */
    private void recordMajorAttentionAsync(Integer year, String keyword, List<GetEnrollmentSchoolMajorPlanRowResp> records) {
        String key = EnrollmentMajorNameUtils.toMajorKey(keyword);
        if (year == null || key.isEmpty() || CollectionUtils.isEmpty(records)) {
            return;
        }
        boolean exactHit = records.stream()
                .anyMatch(r -> key.equals(EnrollmentMajorNameUtils.toMajorKey(r.getMajorName())));
        if (!exactHit) {
            return;
        }
        attentionRecorder.recordAsync(year, key);
    }

    /**
     * 构建查询参数
     *
     * @param req 查询请求
     * @return 查询参数Map
     */
    private Map<String, Object> buildQueryParams(GetEnrollmentSchoolMajorPageReq req) {
        Map<String, Object> params = new HashMap<>();

        if (req.getYear() != null) {
            params.put("year", req.getYear());
        }
        if (StringUtils.isNotBlank(req.getMajorName())) {
            params.put("majorName", req.getMajorName());
        }
        if (StringUtils.isNotBlank(req.getSchoolName())) {
            params.put("schoolName", req.getSchoolName());
        }
        if (StringUtils.isNotBlank(req.getSchoolType())) {
            params.put("schoolType", req.getSchoolType());
        }
        if (req.getIncludeNormal() != null) {
            params.put("includeNormal", req.getIncludeNormal());
        }
        if (req.getIncludeVeteran() != null) {
            params.put("includeVeteran", req.getIncludeVeteran());
        }
        if (req.getIncludePoverty() != null) {
            params.put("includePoverty", req.getIncludePoverty());
        }

        return params;
    }
}
