package com.yoao.plugin.hl.mapper.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentScoreLineImportRow;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentScoreLineEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 历年省控分数线 Mapper 接口
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
public interface EnrollmentScoreLineMapper extends YoaoBaseMapper<EnrollmentScoreLineEntity> {

    /**
     * 分页查询省控分数线列表
     *
     * @param page   分页参数
     * @param params 查询条件
     * @return 分页结果
     */
    IPage<EnrollmentScoreLineEntity> getScoreLinePage(@Param("page") IPage<EnrollmentScoreLineEntity> page,
                                                       @Param("params") Map<String, Object> params);

    /**
     * 查询专业的历年省控分数线
     *
     * @param majorCode 专业代码
     * @return 历年分数线列表
     */
    List<EnrollmentScoreLineEntity> getScoreLineByMajorCode(@Param("majorCode") String majorCode);

    /**
     * 查询专业的历年省控分数线（用于折线图）
     *
     * @param params 查询条件
     * @return 历年分数线列表
     */
    List<Map<String, Object>> getScoreLineChart(@Param("params") Map<String, Object> params);

    /**
     * 查询专业名称列表（用于自动补全）
     *
     * @param majorName 专业名称
     * @return 专业名称列表
     */
    List<String> getMajorNameList(@Param("majorName") String majorName);

    /**
     * 按基名查询历年省控线（剥掉「（含XXX）」括注、去空格后精确匹配，按年份倒序）
     *
     * @param baseName 归一后的专业基名
     * @return 历年分数行
     */
    List<EnrollmentScoreLineEntity> getScoreLineTrend(@Param("baseName") String baseName);

    /**
     * 基名模糊兜底：输入不完整专业名时，取包含该关键词且年份覆盖最多的基名
     *
     * @param keyword 归一后的输入关键词
     * @return 最佳匹配的基名，无命中时返回 null
     */
    String getScoreLineBestBaseName(@Param("keyword") String keyword);

    /**
     * 查询专业基名列表（用于自动补全，已剥掉「（含XXX）」括注去重）
     *
     * @param majorName 专业名称（模糊）
     * @return 基名列表
     */
    List<String> getMajorBaseNameList(@Param("majorName") String majorName);

    /**
     * 本表已有数据的最新年度（热度计数落行用）
     *
     * @return 年度，表为空时返回 null
     */
    Integer getLatestYear();

    /**
     * 导入时批量 upsert：按 (本科专业代码, 年度) 唯一键覆盖，重复导入幂等
     *
     * @param list     待写入的分数行
     * @param operator 操作人ID
     * @return 影响行数
     */
    int upsertImportBatch(@Param("list") List<EnrollmentScoreLineEntity> list, @Param("operator") Long operator);

    /**
     * 查某年度已存在的业务键（用于区分本次是新增还是更新）
     *
     * @param year 年度
     * @return 「专业代码|年度」集合
     */
    List<String> selectKeysByYear(@Param("year") Integer year);

    /**
     * 取上一年度数据作为模板底稿；目标年度之前没有数据时退回最新年度
     *
     * @param year 目标导入年度
     * @return 模板行
     */
    List<EnrollmentScoreLineImportRow> selectTemplateRows(@Param("year") Integer year);
}
