package com.yoao.plugin.hl.mapper.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentSchoolImportRow;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentSchoolEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 招生院校 Mapper 接口
 * </p>
 *
 * @author system
 * @since 2026-11-01
 */
public interface EnrollmentSchoolMapper extends YoaoBaseMapper<EnrollmentSchoolEntity> {

    /**
     * 分页查询招生院校列表
     *
     * @param page   分页参数
     * @param params 查询条件
     * @return 分页结果
     */
    IPage<EnrollmentSchoolEntity> getSchoolPage(@Param("page") IPage<EnrollmentSchoolEntity> page,
                                                @Param("params") Map<String, Object> params);

    /**
     * 查询招生院校详情
     *
     * @param id 院校记录ID
     * @return 院校详情
     */
    EnrollmentSchoolEntity getSchoolDetail(@Param("id") Long id);

    /**
     * 导入时批量 upsert：按 (院校代码, 年度) 唯一键覆盖，重复导入幂等
     *
     * @param list     待写入的院校行
     * @param operator 操作人ID
     * @return 影响行数
     */
    int upsertImportBatch(@Param("list") List<EnrollmentSchoolEntity> list, @Param("operator") Long operator);

    /**
     * 查某年度已存在的业务键（用于区分本次是新增还是更新）
     *
     * @param year 年度
     * @return 「院校代码|年度」集合
     */
    List<String> selectKeysByYear(@Param("year") Integer year);

    /**
     * 取上一年度数据作为模板底稿；目标年度之前没有数据时退回最新年度
     *
     * @param year 目标导入年度
     * @return 模板行
     */
    List<EnrollmentSchoolImportRow> selectTemplateRows(@Param("year") Integer year);
}
