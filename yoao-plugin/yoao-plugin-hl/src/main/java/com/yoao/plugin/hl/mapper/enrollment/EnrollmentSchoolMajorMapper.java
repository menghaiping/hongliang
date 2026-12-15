package com.yoao.plugin.hl.mapper.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentSchoolMajorImportRow;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentSchoolMajorEntity;
import com.yoao.plugin.hl.vo.enrollment.EnrollmentSchoolMajorSummaryVO;
import com.yoao.plugin.hl.vo.enrollment.GetEnrollmentSchoolMajorPageResp;
import com.yoao.plugin.hl.vo.enrollment.GetEnrollmentSchoolMajorStatResp;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 院校招生专业 Mapper 接口
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
public interface EnrollmentSchoolMajorMapper extends YoaoBaseMapper<EnrollmentSchoolMajorEntity> {

    /**
     * 分页查询院校招生专业列表
     *
     * @param page   分页参数
     * @param params 查询条件
     * @return 分页结果
     */
    IPage<EnrollmentSchoolMajorEntity> getSchoolMajorPage(@Param("page") IPage<EnrollmentSchoolMajorEntity> page,
                                                          @Param("params") Map<String, Object> params);

    /**
     * 查询招生计划汇总统计
     *
     * @param params 查询条件
     * @return 汇总统计结果
     */
    EnrollmentSchoolMajorSummaryVO getSchoolMajorSummary(@Param("params") Map<String, Object> params);

    /**
     * 查询专业列表（用于自动补全）
     *
     * @param majorName 专业名称
     * @return 专业列表
     */
    List<String> getMajorNameList(@Param("majorName") String majorName);

    /**
     * 门户「招生院校与专业查询」页列表：Tab1 传 majorName、Tab2 传 schoolName，同一接口复用
     *
     * @param page   分页参数
     * @param params 查询条件（year 必须已解析，不能为空）
     * @return 列表分页结果
     */
    IPage<GetEnrollmentSchoolMajorPageResp> getPortalPage(@Param("page") IPage<GetEnrollmentSchoolMajorPageResp> page,
                                                          @Param("params") Map<String, Object> params);

    /**
     * 门户页统计：院校合计数量（公办 / 民办 / 共）与专业数
     *
     * @param params 查询条件
     * @return 统计结果，不含热度
     */
    GetEnrollmentSchoolMajorStatResp getPortalStat(@Param("params") Map<String, Object> params);

    /**
     * 门户页可选招生年度（倒序）
     *
     * @return 年度列表
     */
    List<Integer> getPortalYearList();

    /**
     * 门户页院校名自动补全（按年度）
     *
     * @param schoolName 院校名称（模糊）
     * @param year       招生年度，为空则不限年度
     * @return 院校名称列表，最多 20 条
     */
    List<String> getPortalSchoolNameList(@Param("schoolName") String schoolName, @Param("year") Integer year);

    /**
     * 门户页专业名自动补全（按年度）
     *
     * @param majorName 专业名称（模糊）
     * @param year      招生年度，为空则不限年度
     * @return 专业名称列表，最多 20 条
     */
    List<String> getPortalMajorNameList(@Param("majorName") String majorName, @Param("year") Integer year);

    /**
     * 库内最新的院校专业数据年度，用于请求未传 year 时的默认值
     *
     * @return 年度，表为空时返回 null
     */
    Integer getLatestYear();

    /**
     * 导入时批量 upsert：按 (院校代码, 专业代码, 年度) 唯一键覆盖，重复导入幂等
     *
     * @param list     待写入的招生专业行
     * @param operator 操作人ID
     * @return 影响行数
     */
    int upsertImportBatch(@Param("list") List<EnrollmentSchoolMajorEntity> list,
                          @Param("operator") Long operator);

    /**
     * 查某年度已存在的业务键（用于区分本次是新增还是更新）
     *
     * @param year 年度
     * @return 「院校代码|专业代码|年度」集合
     */
    List<String> selectKeysByYear(@Param("year") Integer year);

    /**
     * 取上一年度数据作为模板底稿；目标年度之前没有数据时退回最新年度
     *
     * @param year 目标导入年度
     * @return 模板行
     */
    List<EnrollmentSchoolMajorImportRow> selectTemplateRows(@Param("year") Integer year);
}
