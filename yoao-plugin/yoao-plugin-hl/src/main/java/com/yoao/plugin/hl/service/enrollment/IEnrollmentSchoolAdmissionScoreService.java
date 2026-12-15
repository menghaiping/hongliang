package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.yoao.plugin.hl.dto.enrollment.GetSchoolAdmissionScorePageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentSchoolAdmissionScoreEntity;
import com.yoao.plugin.hl.vo.enrollment.GetSchoolAdmissionScorePageResp;
import com.yoao.plugin.hl.vo.enrollment.GetSchoolScoreMatrixResp;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 院校录取分数 Service 接口
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
public interface IEnrollmentSchoolAdmissionScoreService extends IService<EnrollmentSchoolAdmissionScoreEntity> {

    /**
     * 分页查询院校录取分数列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    IPage<GetSchoolAdmissionScorePageResp> getSchoolAdmissionScorePage(GetSchoolAdmissionScorePageReq req);

    /**
     * 查询专业的历年录取分数（用于折线图）
     *
     * @param majorCode 专业代码
     * @param schoolCode 院校代码
     * @return 历年录取分数列表
     */
    List<EnrollmentSchoolAdmissionScoreEntity> getScoreHistoryByMajorAndSchool(String majorCode, String schoolCode);

    /**
     * 查询专业名称列表（用于自动补全）
     *
     * @param majorName 专业名称
     * @param baseName  是否只返回基名（剥掉「（建档立卡）」等计划类型后缀，与矩阵查询同口径）
     * @return 专业名称列表
     */
    List<String> getMajorNameList(String majorName, Boolean baseName);

    /**
     * 查询院校名称列表（用于自动补全）
     *
     * @param schoolName 院校名称
     * @return 院校名称列表
     */
    List<String> getSchoolNameList(String schoolName);

    /**
     * 查询专业的录取分数统计
     *
     * @param req 查询请求
     * @return 统计结果
     */
    Map<String, Object> getMajorScoreStatistics(GetSchoolAdmissionScorePageReq req);

    /**
     * 门户页「院校录取分数线查询」：按专业名返回「院校 × 年度」矩阵
     * （分数 / 未公布 / 未招生三态 + 省控线行 + 热度）
     *
     * @param majorName 专业名称（支持完整名/基名/不完整关键词）
     * @param startYear 起始年度，为空时按 endYear 往前推 5 年
     * @param endYear   结束年度，为空时取录取分数/招生计划/省控线三表最大年度
     * @param planTypes 参与合并的计划类型，为空时默认 normal+poverty
     * @return 矩阵响应
     */
    GetSchoolScoreMatrixResp getSchoolScoreMatrix(String majorName, Integer startYear, Integer endYear,
                                                 List<String> planTypes);

    /**
     * 查询专业的累计被查询人次（跨年度汇总）
     *
     * @param majorName 专业名称
     * @return 人次，无记录时为 0
     */
    Integer getMajorHeat(String majorName);
}
