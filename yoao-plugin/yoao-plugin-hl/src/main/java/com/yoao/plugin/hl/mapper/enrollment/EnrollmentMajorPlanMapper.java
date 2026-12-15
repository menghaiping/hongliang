package com.yoao.plugin.hl.mapper.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentMajorPlanEntity;
import com.yoao.plugin.hl.vo.enrollment.EnrollmentSchoolMajorSummaryVO;
import com.yoao.plugin.hl.vo.enrollment.GetEnrollmentMajorPlanPageResp;
import com.yoao.plugin.hl.vo.enrollment.GetEnrollmentSchoolMajorPlanRowResp;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 分专业招生计划 Mapper 接口
 * </p>
 * <p>
 * 计划数、学费、住宿费的唯一权威来源表是 enrollment_major_plan，
 * enrollment_school_major 只承载「院校 × 国标专业」的属性（师范/艺术/备注）。
 * </p>
 *
 * @author system
 * @since 2026-11-01
 */
public interface EnrollmentMajorPlanMapper extends YoaoBaseMapper<EnrollmentMajorPlanEntity> {

    /**
     * 分页查询招生计划明细（后台管理用，一行 = 年度 × 招生院校代号 × 类别 × 计划类型）
     *
     * @param page   分页参数
     * @param params 查询条件
     * @return 明细分页结果
     */
    IPage<EnrollmentMajorPlanEntity> getPlanPage(@Param("page") IPage<EnrollmentMajorPlanEntity> page,
                                                 @Param("params") Map<String, Object> params);

    /**
     * 分页查询招生计划（门户用，同一年度同一院校同一类别的普通/退役/建档立卡合并为一行）
     *
     * @param page   分页参数
     * @param params 查询条件
     * @return 聚合后的招生计划
     */
    IPage<GetEnrollmentMajorPlanPageResp> getMajorPlanPage(@Param("page") IPage<GetEnrollmentMajorPlanPageResp> page,
                                                           @Param("params") Map<String, Object> params);

    /**
     * 分页查询院校招生计划明细（门户页「院校招生计划查询」，一行 = 专业类别 × 计划类型）
     *
     * @param page   分页参数
     * @param params 查询条件
     * @return 按计划类型展开后的明细
     */
    IPage<GetEnrollmentSchoolMajorPlanRowResp> getSchoolPlanPage(@Param("page") IPage<GetEnrollmentSchoolMajorPlanRowResp> page,
                                                                 @Param("params") Map<String, Object> params);

    /**
     * 分页查询专业招生计划明细（门户页「专业招生计划查询」，一行 = 院校 × 类别 × 计划类型）
     *
     * @param page   分页参数
     * @param params 查询条件
     * @return 按计划类型展开后的明细
     */
    IPage<GetEnrollmentSchoolMajorPlanRowResp> getMajorPlanRows(@Param("page") IPage<GetEnrollmentSchoolMajorPlanRowResp> page,
                                                                @Param("params") Map<String, Object> params);

    /**
     * 查询招生计划汇总（公办/民办 × 三种计划类型）
     *
     * @param params 查询条件
     * @return 汇总统计
     */
    EnrollmentSchoolMajorSummaryVO getMajorPlanSummary(@Param("params") Map<String, Object> params);

    /**
     * 查询院校的分布统计（按办学性质分组）
     *
     * @param params 查询条件
     * @return 分布统计
     */
    List<Map<String, Object>> getMajorPlanDistribution(@Param("params") Map<String, Object> params);

    /**
     * 查询学费区间统计
     *
     * @param params 查询条件
     * @return 最低/最高/平均学费
     */
    Map<String, Object> getMajorPlanTuitionRange(@Param("params") Map<String, Object> params);

    /**
     * 查询专业名称列表（自动补全，已剥离学制括注）
     *
     * @param majorName 专业名称
     * @param year      招生年度，为空时不限年度
     * @return 专业名称列表
     */
    List<String> getPlanMajorNameList(@Param("majorName") String majorName, @Param("year") Integer year);

    /**
     * 查询院校名称列表（自动补全）
     *
     * @param schoolName 院校名称
     * @param year       招生年度，为空时不限年度
     * @return 院校名称列表
     */
    List<String> getPlanSchoolNameList(@Param("schoolName") String schoolName, @Param("year") Integer year);

    /**
     * 查询已有数据的招生年度（倒序），供前端年份下拉使用
     *
     * @return 年度列表
     */
    List<Integer> getPlanYearList();
}
