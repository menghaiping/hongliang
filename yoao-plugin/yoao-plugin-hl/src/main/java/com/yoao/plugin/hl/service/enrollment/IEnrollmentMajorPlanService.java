package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.yoao.plugin.hl.dto.enrollment.GetEnrollmentSchoolMajorPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentMajorPlanEntity;
import com.yoao.plugin.hl.vo.enrollment.EnrollmentSchoolMajorSummaryVO;
import com.yoao.plugin.hl.vo.enrollment.GetEnrollmentMajorPlanPageResp;
import com.yoao.plugin.hl.vo.enrollment.GetEnrollmentSchoolMajorPlanRowResp;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 分专业招生计划 Service 接口
 * </p>
 *
 * @author system
 * @since 2026-11-01
 */
public interface IEnrollmentMajorPlanService extends IService<EnrollmentMajorPlanEntity> {

    /**
     * 分页查询招生计划明细（后台管理用）
     *
     * @param req 查询请求
     * @return 明细分页结果
     */
    IPage<EnrollmentMajorPlanEntity> getPlanPage(GetEnrollmentSchoolMajorPageReq req);

    /**
     * 分页查询招生计划（门户用，三种计划类型合并为一行）
     * <p>
     * 用 GetEnrollmentMajorPlanPageResp 而不是名单表的 GetEnrollmentSchoolMajorPageResp：
     * 后者的计划四列是 enrollment_school_major 里的派生副本，已降级只读并从该 VO 删除；
     * 这里的四列是对 enrollment_major_plan.plan_count 的实时求和，属权威值。
     *
     * @param req 查询请求
     * @return 招生计划分页结果
     */
    IPage<GetEnrollmentMajorPlanPageResp> getMajorPlanPage(GetEnrollmentSchoolMajorPageReq req);

    /**
     * 分页查询院校招生计划明细（门户页「院校招生计划查询」，一行 = 专业 × 计划类型）
     *
     * @param req 查询请求
     * @return 按计划类型展开后的明细
     */
    IPage<GetEnrollmentSchoolMajorPlanRowResp> getSchoolPlanPage(GetEnrollmentSchoolMajorPageReq req);

    /**
     * 分页查询专业招生计划明细（门户页「专业招生计划查询」，一行 = 院校 × 计划类型）
     *
     * @param req 查询请求
     * @return 按计划类型展开后的明细
     */
    IPage<GetEnrollmentSchoolMajorPlanRowResp> getMajorPlanRows(GetEnrollmentSchoolMajorPageReq req);

    /**
     * 查询本科专业的累计被查询人次（热度）
     *
     * @param year      招生年度
     * @param majorName 专业名称
     * @return 累计人次，无记录时为 0
     */
    Integer getMajorHeat(Integer year, String majorName);

    /**
     * 查询招生计划汇总统计
     *
     * @param req 查询请求
     * @return 汇总统计结果
     */
    EnrollmentSchoolMajorSummaryVO getMajorPlanSummary(GetEnrollmentSchoolMajorPageReq req);

    /**
     * 查询院校分布统计
     *
     * @param req 查询请求
     * @return 院校分布统计结果
     */
    List<Map<String, Object>> getMajorPlanDistribution(GetEnrollmentSchoolMajorPageReq req);

    /**
     * 查询学费区间统计
     *
     * @param req 查询请求
     * @return 学费区间统计结果
     */
    Map<String, Object> getMajorPlanTuitionRange(GetEnrollmentSchoolMajorPageReq req);

    /**
     * 查询专业名称列表（用于自动补全，已剥离学制括注）
     *
     * @param majorName 专业名称
     * @param year      招生年度，为空时不限年度
     * @return 专业名称列表
     */
    List<String> getMajorNameList(String majorName, Integer year);

    /**
     * 查询院校名称列表（用于自动补全）
     *
     * @param schoolName 院校名称
     * @param year       招生年度，为空时不限年度
     * @return 院校名称列表
     */
    List<String> getSchoolNameList(String schoolName, Integer year);

    /**
     * 查询已有招生计划数据的年度
     *
     * @return 年度列表（倒序）
     */
    List<Integer> getYearList();

    /**
     * 人工新增/修改招生计划后打上人工编辑标记，重跑 ETL 时不被覆盖
     *
     * @param entity 招生计划
     * @return 是否保存成功
     */
    boolean saveOrUpdateByManual(EnrollmentMajorPlanEntity entity);
}
