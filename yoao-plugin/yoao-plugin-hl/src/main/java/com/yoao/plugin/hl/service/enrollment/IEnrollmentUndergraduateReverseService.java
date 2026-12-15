package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.yoao.plugin.hl.dto.enrollment.GetUndergraduateReverseQueryReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentJuniorMajorMappingEntity;
import com.yoao.plugin.hl.vo.enrollment.GetUndergraduateReverseBoardResp;
import com.yoao.plugin.hl.vo.enrollment.GetUndergraduateReverseQueryResp;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 本科反向查询 Service 接口
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
public interface IEnrollmentUndergraduateReverseService extends IService<EnrollmentJuniorMajorMappingEntity> {

    /**
     * 分页查询本科反向查询列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    IPage<EnrollmentJuniorMajorMappingEntity> getUndergraduateReversePage(GetUndergraduateReverseQueryReq req);

    /**
     * 查询本科专业可接收的专科专业列表
     *
     * @param majorCode 本科专业代码
     * @param year      年份
     * @return 查询结果
     */
    GetUndergraduateReverseQueryResp getJuniorMajorListByMajorCode(String majorCode, Integer year);

    /**
     * 查询本科专业名称列表（用于自动补全）
     *
     * @param majorName 本科专业名称
     * @return 本科专业名称列表
     */
    List<String> getMajorNameList(String majorName);

    /**
     * 查询专科专业名称列表（用于自动补全）
     *
     * @param juniorName 专科专业名称
     * @return 专科专业名称列表
     */
    List<String> getJuniorNameList(String juniorName);

    /**
     * 按本科专业名 + 年度一次返回整页数据（门户页「本科反向查询」）
     *
     * @param majorName 本科专业名称
     * @param year      年度，为空时取对照表最新年度
     * @return 整页数据
     */
    GetUndergraduateReverseBoardResp getReverseBoard(String majorName, Integer year);

    /**
     * 查询本科专业统计信息
     *
     * @param req 查询请求
     * @return 统计结果
     */
    Map<String, Object> getUndergraduateStatistics(GetUndergraduateReverseQueryReq req);
}
