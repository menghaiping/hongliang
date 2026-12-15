package com.yoao.plugin.hl.mapper.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentJuniorMajorMappingEntity;
import com.yoao.plugin.hl.vo.enrollment.GetMajorFilterPageResp;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 报考专业筛选 Mapper 接口
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
public interface EnrollmentMajorFilterMapper extends YoaoBaseMapper<EnrollmentJuniorMajorMappingEntity> {

    /**
     * 分页查询报考专业筛选列表
     *
     * @param page   分页参数
     * @param params 查询条件
     * @return 分页结果
     */
    IPage<GetMajorFilterPageResp> getMajorFilterPage(@Param("page") IPage<GetMajorFilterPageResp> page,
                                                      @Param("params") Map<String, Object> params);

    /**
     * 查询考试科目列表（用于筛选）
     *
     * @param year 年份
     * @return 考试科目列表
     */
    List<String> getExamSubjectList(@Param("year") Integer year);

    /**
     * 查询就读城市列表（用于筛选）
     *
     * @param year 年份
     * @return 就读城市列表
     */
    List<String> getStudyCityList(@Param("year") Integer year);

    /**
     * 查询办学性质列表（用于筛选）
     *
     * @param year 年份
     * @return 办学性质列表
     */
    List<String> getSchoolTypeList(@Param("year") Integer year);

    /**
     * 查询专科专业名称列表（用于自动补全）
     *
     * @param juniorName 专科专业名称
     * @return 专科专业名称列表
     */
    List<String> getJuniorNameList(@Param("juniorName") String juniorName);
}
