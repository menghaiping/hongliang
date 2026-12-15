package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.yoao.plugin.hl.dto.enrollment.GetMajorFilterPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentJuniorMajorMappingEntity;
import com.yoao.plugin.hl.vo.enrollment.GetMajorFilterPageResp;

import java.util.List;

/**
 * <p>
 * 报考专业筛选 Service 接口
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
public interface IEnrollmentMajorFilterService extends IService<EnrollmentJuniorMajorMappingEntity> {

    /**
     * 分页查询报考专业筛选列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    IPage<GetMajorFilterPageResp> getMajorFilterPage(GetMajorFilterPageReq req);

    /**
     * 查询考试科目列表（用于筛选）
     *
     * @param year 年份
     * @return 考试科目列表
     */
    List<String> getExamSubjectList(Integer year);

    /**
     * 查询就读城市列表（用于筛选）
     *
     * @param year 年份
     * @return 就读城市列表
     */
    List<String> getStudyCityList(Integer year);

    /**
     * 查询办学性质列表（用于筛选）
     *
     * @param year 年份
     * @return 办学性质列表
     */
    List<String> getSchoolTypeList(Integer year);

    /**
     * 查询专科专业名称列表（用于自动补全）
     *
     * @param juniorName 专科专业名称
     * @return 专科专业名称列表
     */
    List<String> getJuniorNameList(String juniorName);
}
