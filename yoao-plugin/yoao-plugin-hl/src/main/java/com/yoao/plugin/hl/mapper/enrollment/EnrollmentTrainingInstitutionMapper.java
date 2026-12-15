package com.yoao.plugin.hl.mapper.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentTrainingInstitutionImportRow;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentTrainingInstitutionEntity;
import com.yoao.plugin.hl.vo.enrollment.TrainingBrandRow;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 培训机构 Mapper 接口
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
public interface EnrollmentTrainingInstitutionMapper extends YoaoBaseMapper<EnrollmentTrainingInstitutionEntity> {

    /**
     * 分页查询培训机构列表
     *
     * @param page   分页参数
     * @param params 查询条件
     * @return 分页结果
     */
    IPage<EnrollmentTrainingInstitutionEntity> getTrainingInstitutionPage(@Param("page") IPage<EnrollmentTrainingInstitutionEntity> page,
                                                                           @Param("params") Map<String, Object> params);

    /**
     * 查询培训机构详情
     *
     * @param id 机构ID
     * @return 机构详情
     */
    EnrollmentTrainingInstitutionEntity getInstitutionDetail(@Param("id") Long id);

    /**
     * 查询开课地区列表（用于下拉框）
     *
     * @param openingRegion 开课地区
     * @return 开课地区列表
     */
    List<String> getOpeningRegionList(@Param("openingRegion") String openingRegion);

    /**
     * 查询机构名称列表（用于自动补全）
     *
     * @param institutionName 机构名称
     * @return 机构名称列表
     */
    List<String> getInstitutionNameList(@Param("institutionName") String institutionName);

    /**
     * 分页查询培训机构列表页卡片
     *
     * @param page   分页参数
     * @param params 查询条件（keyword / region / course / sortBy）
     * @return 分页结果
     */
    IPage<TrainingBrandRow> getBrandPage(@Param("page") IPage<TrainingBrandRow> page,
                                         @Param("params") Map<String, Object> params);

    /**
     * 查询培训机构详情页原始行
     *
     * @param id 机构ID
     * @return 中间行，不存在时返回 null
     */
    TrainingBrandRow getBrandDetailRow(@Param("id") Long id);

    /**
     * 取回全部 offered_courses 原始串，由 Service 切分成原子科目名
     *
     * @return 科目串列表
     */
    List<String> getRawCourseStrList();

    /**
     * 查询培训机构统计信息
     *
     * @param params 查询条件
     * @return 统计结果
     */
    Map<String, Object> getInstitutionStatistics(@Param("params") Map<String, Object> params);

    /**
     * 导入时批量 upsert：按机构名称唯一键覆盖，重复导入幂等。
     * 不更新 remark 列，避免把后台配好的 logo（存在 remark 的 logo= 键里）冲掉
     *
     * @param list     待写入的机构行
     * @param operator 操作人ID
     * @return 影响行数
     */
    int upsertImportBatch(@Param("list") List<EnrollmentTrainingInstitutionEntity> list,
                          @Param("operator") Long operator);

    /**
     * 查库里已存在的机构名称（用于区分本次是新增还是更新）
     *
     * @return 机构名称集合
     */
    List<String> selectImportKeys();

    /**
     * 取全部现有机构作为模板底稿
     *
     * @return 模板行
     */
    List<EnrollmentTrainingInstitutionImportRow> selectTemplateRows();
}
