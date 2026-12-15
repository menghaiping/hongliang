package com.yoao.plugin.hl.mapper.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentJuniorMajorMappingEntity;
import com.yoao.plugin.hl.vo.enrollment.GetUndergraduateReverseQueryResp;
import com.yoao.plugin.hl.vo.enrollment.ScoreLineChartResp;
import com.yoao.plugin.hl.vo.enrollment.UndergraduateReverseRow;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 本科反向查询 Mapper 接口
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
public interface EnrollmentUndergraduateReverseMapper extends YoaoBaseMapper<EnrollmentJuniorMajorMappingEntity> {

    /**
     * 分页查询本科反向查询列表
     *
     * @param page   分页参数
     * @param params 查询条件
     * @return 分页结果
     */
    IPage<EnrollmentJuniorMajorMappingEntity> getUndergraduateReversePage(@Param("page") IPage<EnrollmentJuniorMajorMappingEntity> page,
                                                                           @Param("params") Map<String, Object> params);

    /**
     * 查询本科专业可接收的专科专业列表
     *
     * @param majorCode 本科专业代码
     * @param year      年份
     * @return 专科专业列表
     */
    List<GetUndergraduateReverseQueryResp.JuniorMajorInfo> getJuniorMajorListByMajorCode(@Param("majorCode") String majorCode,
                                                                                          @Param("year") Integer year);

    /**
     * 查询本科专业名称列表（用于自动补全）
     *
     * @param majorName 本科专业名称
     * @return 本科专业名称列表
     */
    List<String> getMajorNameList(@Param("majorName") String majorName);

    /**
     * 查询专科专业名称列表（用于自动补全）
     *
     * @param juniorName 专科专业名称
     * @return 专科专业名称列表
     */
    List<String> getJuniorNameList(@Param("juniorName") String juniorName);

    /**
     * 查询对照表覆盖的年度
     *
     * @return 年度列表，倒序
     */
    List<Integer> getReverseYears();

    /**
     * 按本科专业基名拉指定年度的全部对照行
     *
     * @param majorName 本科专业基名（已剥掉括号后缀）
     * @param year      年度
     * @return 对照行
     */
    List<UndergraduateReverseRow> getReverseRows(@Param("majorName") String majorName,
                                                 @Param("year") Integer year);

    /**
     * 基名精确匹配不到时按关键词兜底，取最贴关键词的基名
     *
     * @param keyword 用户输入的关键词
     * @param year    年度
     * @return 基名，找不到时返回 null
     */
    String getReverseBestMajorName(@Param("keyword") String keyword, @Param("year") Integer year);

    /**
     * 查询同一招考代号、同一年度下的全部本科专业名
     *
     * @param enrollMajorCode 招考代号
     * @param year            年度
     * @return 本科专业基名列表
     */
    List<String> getRelatedMajorNames(@Param("enrollMajorCode") String enrollMajorCode,
                                      @Param("year") Integer year);

    /**
     * 按招考代号查历年省控分数线
     *
     * @param enrollMajorCode 招考代号
     * @return 按年份升序的数据点
     */
    List<ScoreLineChartResp.ScoreLinePoint> getScoreLineByEnrollCode(@Param("enrollMajorCode") String enrollMajorCode);

    /**
     * 查询本科专业统计信息
     *
     * @param params 查询条件
     * @return 统计结果
     */
    Map<String, Object> getUndergraduateStatistics(@Param("params") Map<String, Object> params);
}
