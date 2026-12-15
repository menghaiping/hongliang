package com.yoao.plugin.hl.mapper.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentMajorSubjectEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 本科专业考试科目映射 Mapper 接口
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
public interface EnrollmentMajorSubjectMapper extends YoaoBaseMapper<EnrollmentMajorSubjectEntity> {

    /**
     * 分页查询本科专业考试科目列表
     *
     * @param page   分页参数
     * @param params 查询条件
     * @return 分页结果
     */
    IPage<EnrollmentMajorSubjectEntity> getMajorSubjectPage(@Param("page") IPage<EnrollmentMajorSubjectEntity> page,
                                                             @Param("params") Map<String, Object> params);

    /**
     * 根据专业代码查询考试科目
     *
     * @param majorCode 专业代码
     * @return 考试科目列表
     */
    List<EnrollmentMajorSubjectEntity> getSubjectByMajorCode(@Param("majorCode") String majorCode);
}
