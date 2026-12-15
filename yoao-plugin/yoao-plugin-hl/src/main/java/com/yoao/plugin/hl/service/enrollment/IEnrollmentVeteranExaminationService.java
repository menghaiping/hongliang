package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.yoao.plugin.hl.dto.enrollment.GetVeteranExaminationPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentVeteranExaminationEntity;
import com.yoao.plugin.hl.vo.enrollment.GetVeteranExamBoardResp;
import com.yoao.plugin.hl.vo.enrollment.GetVeteranExaminationPageResp;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 退役士兵考查 Service 接口
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
public interface IEnrollmentVeteranExaminationService extends IService<EnrollmentVeteranExaminationEntity> {

    /**
     * 分页查询退役士兵考查列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    IPage<GetVeteranExaminationPageResp> getVeteranExaminationPage(GetVeteranExaminationPageReq req);

    /**
     * 查询考查类别列表（用于筛选）
     *
     * @param year 年份
     * @return 考查类别列表
     */
    List<String> getExaminationCategoryList(Integer year);

    /**
     * 查询院校名称列表（用于自动补全）
     *
     * @param schoolName 院校名称
     * @return 院校名称列表
     */
    List<String> getSchoolNameList(String schoolName);

    /**
     * 查询专业名称列表（用于自动补全）
     *
     * @param majorName 专业名称
     * @return 专业名称列表
     */
    List<String> getMajorNameList(String majorName);

    /**
     * 查询退役士兵考查统计
     *
     * @param req 查询请求
     * @return 统计结果
     */
    Map<String, Object> getVeteranExaminationStatistics(GetVeteranExaminationPageReq req);

    /**
     * 查询联合考查页数据（门户页面整页：专业名 + 考查类别 + 牵头高校 + 配合高校）
     *
     * @param majorName 专业名称（页面输入框）
     * @param year      年度（可选，默认该专业最新有数据的年度）
     * @return 联合考查页数据
     */
    GetVeteranExamBoardResp getVeteranExamBoard(String majorName, Integer year);
}
