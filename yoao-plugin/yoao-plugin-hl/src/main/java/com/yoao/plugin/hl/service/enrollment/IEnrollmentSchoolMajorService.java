package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.yoao.plugin.hl.dto.enrollment.GetEnrollmentSchoolMajorPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentSchoolMajorEntity;
import com.yoao.plugin.hl.vo.enrollment.EnrollmentSchoolMajorSummaryVO;
import com.yoao.plugin.hl.vo.enrollment.GetEnrollmentSchoolMajorPageResp;
import com.yoao.plugin.hl.vo.enrollment.GetEnrollmentSchoolMajorStatResp;

import java.util.List;

/**
 * <p>
 * 院校招生专业 Service 接口
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
public interface IEnrollmentSchoolMajorService extends IService<EnrollmentSchoolMajorEntity> {

    /**
     * 分页查询院校招生计划
     *
     * @param req 查询请求
     * @return 分页结果
     */
    IPage<GetEnrollmentSchoolMajorPageResp> getSchoolMajorPage(GetEnrollmentSchoolMajorPageReq req);

    /**
     * 查询招生计划汇总统计
     *
     * @param req 查询请求
     * @return 汇总统计结果
     */
    EnrollmentSchoolMajorSummaryVO getSchoolMajorSummary(GetEnrollmentSchoolMajorPageReq req);

    /**
     * 查询专业名称列表（用于自动补全）
     *
     * @param majorName 专业名称
     * @return 专业名称列表
     */
    List<String> getMajorNameList(String majorName);

    /**
     * 门户「招生院校与专业查询」页列表
     *
     * @param req 查询请求
     * @return 列表分页结果
     */
    IPage<GetEnrollmentSchoolMajorPageResp> getPortalPage(GetEnrollmentSchoolMajorPageReq req);

    /**
     * 门户页统计（院校合计数量 + 专业数 + 热度）
     *
     * @param req 查询请求
     * @return 统计结果
     */
    GetEnrollmentSchoolMajorStatResp getPortalStat(GetEnrollmentSchoolMajorPageReq req);

    /**
     * 门户页可选招生年度
     *
     * @return 年度列表（倒序）
     */
    List<Integer> getPortalYearList();

    /**
     * 门户页院校名自动补全
     *
     * @param schoolName 院校名称（模糊）
     * @param year       招生年度，为空取最新年度
     * @return 院校名称列表
     */
    List<String> getPortalSchoolNameList(String schoolName, Integer year);

    /**
     * 门户页专业名自动补全
     *
     * @param majorName 专业名称（模糊）
     * @param year      招生年度，为空取最新年度
     * @return 专业名称列表
     */
    List<String> getPortalMajorNameList(String majorName, Integer year);
}
