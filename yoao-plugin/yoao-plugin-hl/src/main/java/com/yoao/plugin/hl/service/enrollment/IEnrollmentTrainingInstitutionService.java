package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.yoao.plugin.hl.dto.enrollment.GetTrainingBrandPageReq;
import com.yoao.plugin.hl.dto.enrollment.GetTrainingInstitutionPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentTrainingInstitutionEntity;
import com.yoao.plugin.hl.vo.enrollment.GetTrainingBrandDetailResp;
import com.yoao.plugin.hl.vo.enrollment.GetTrainingBrandListResp;
import com.yoao.plugin.hl.vo.enrollment.GetTrainingInstitutionPageResp;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 培训机构 Service 接口
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
public interface IEnrollmentTrainingInstitutionService extends IService<EnrollmentTrainingInstitutionEntity> {

    /**
     * 分页查询培训机构列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    IPage<GetTrainingInstitutionPageResp> getTrainingInstitutionPage(GetTrainingInstitutionPageReq req);

    /**
     * 查询培训机构详情
     *
     * @param id 机构ID
     * @return 机构详情
     */
    EnrollmentTrainingInstitutionEntity getInstitutionDetail(Long id);

    /**
     * 查询开课地区列表（用于下拉框）
     *
     * @param openingRegion 开课地区
     * @return 开课地区列表
     */
    List<String> getOpeningRegionList(String openingRegion);

    /**
     * 查询机构名称列表（用于自动补全）
     *
     * @param institutionName 机构名称
     * @return 机构名称列表
     */
    List<String> getInstitutionNameList(String institutionName);

    /**
     * 查询培训机构统计信息
     *
     * @param req 查询请求
     * @return 统计结果
     */
    Map<String, Object> getInstitutionStatistics(GetTrainingInstitutionPageReq req);

    /**
     * 新增培训机构。logo 没有独立列，会把 logoUrl 合并进 remark 的「logo=」键
     *
     * @param entity 机构实体
     * @return 是否成功
     */
    boolean saveInstitution(EnrollmentTrainingInstitutionEntity entity);

    /**
     * 修改培训机构。logo 没有独立列，会把 logoUrl 合并进 remark 的「logo=」键
     *
     * @param entity 机构实体
     * @return 是否成功
     */
    boolean updateInstitution(EnrollmentTrainingInstitutionEntity entity);

    /**
     * 分页查询培训机构列表页卡片（门户）
     *
     * @param req 查询请求
     * @return 分页结果，地区 / 科目已拆成标签，校区数已算好
     */
    IPage<GetTrainingBrandListResp> getBrandPage(GetTrainingBrandPageReq req);

    /**
     * 查询培训机构详情页（门户）
     *
     * @param id 机构ID
     * @return 详情；不存在时 hasData=false，其余字段为空
     */
    GetTrainingBrandDetailResp getBrandDetail(Long id);

    /**
     * 查询开设科目下拉框的原子科目名列表
     *
     * @return 科目名列表，拼音序
     */
    List<String> getCourseList();
}
