package com.yoao.plugin.hl.mapper.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentSchoolAdmissionScoreImportRow;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentSchoolAdmissionScoreEntity;
import com.yoao.plugin.hl.vo.enrollment.SchoolScoreCellRow;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 院校录取分数 Mapper 接口
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
public interface EnrollmentSchoolAdmissionScoreMapper extends YoaoBaseMapper<EnrollmentSchoolAdmissionScoreEntity> {

    /**
     * 分页查询院校录取分数列表
     *
     * @param page   分页参数
     * @param params 查询条件
     * @return 分页结果
     */
    IPage<EnrollmentSchoolAdmissionScoreEntity> getSchoolAdmissionScorePage(@Param("page") IPage<EnrollmentSchoolAdmissionScoreEntity> page,
                                                                             @Param("params") Map<String, Object> params);

    /**
     * 查询专业的历年录取分数（用于折线图）
     *
     * @param majorCode 专业代码
     * @param schoolCode 院校代码
     * @return 历年录取分数列表
     */
    List<EnrollmentSchoolAdmissionScoreEntity> getScoreHistoryByMajorAndSchool(@Param("majorCode") String majorCode,
                                                                                @Param("schoolCode") String schoolCode);

    /**
     * 查询专业名称列表（用于自动补全）
     *
     * @param majorName 专业名称
     * @return 专业名称列表
     */
    List<String> getMajorNameList(@Param("majorName") String majorName);

    /**
     * 查询院校名称列表（用于自动补全）
     *
     * @param schoolName 院校名称
     * @return 院校名称列表
     */
    List<String> getSchoolNameList(@Param("schoolName") String schoolName);

    /**
     * 查询专业的录取分数统计
     *
     * @param params 查询条件
     * @return 统计结果
     */
    Map<String, Object> getMajorScoreStatistics(@Param("params") Map<String, Object> params);

    /**
     * 门户矩阵的分数单元格：年度 × 院校（已按院校字典补全）× 计划类型 → 录取最低分
     *
     * @param params 查询条件：startYear/endYear/majorNames/planTypes
     * @return 扁平单元格行
     */
    List<SchoolScoreCellRow> getSchoolScoreCells(@Param("params") Map<String, Object> params);

    /**
     * 门户矩阵的「未公布」证据：从招生计划表取「该年该院校该计划类型招过生」的集合。
     * 录取分数表只存已公布的行，靠本查询才能把「未公布」与「未招生」区分开。
     *
     * @param params 查询条件：startYear/endYear/majorNames/planTypes
     * @return 存在招生的年度 × 院校 × 计划类型
     */
    List<SchoolScoreCellRow> getPlanEnrollmentPresence(@Param("params") Map<String, Object> params);

    /**
     * 录取分数/招生计划/省控线三张表的最大年度，作为矩阵年度区间锚点
     *
     * @return 最大年度，无数据时为 0
     */
    Integer getLatestEnrollmentYear();

    /**
     * 专业基名模糊兑底：输入不完整专业名时，取包含该关键词且行数最多的基名
     *
     * @param keyword 归一后的输入关键词
     * @return 最佳匹配的基名，无命中时返回 null
     */
    String getScoreBaseName(@Param("keyword") String keyword);

    /**
     * 查询专业基名列表（已剥计划类型/学制括注，用于门户自动补全）
     *
     * @param majorName 专业名称模糊条件
     * @return 基名列表
     */
    List<String> getScoreBaseNameList(@Param("majorName") String majorName);

    /**
     * 导入时批量 upsert：按 (COALESCE(院校代码, 院校名称), 专业名称, 年度) 唯一键覆盖，重复导入幂等
     *
     * @param list     待写入的录取分数行
     * @param operator 操作人ID
     * @return 影响行数
     */
    int upsertImportBatch(@Param("list") List<EnrollmentSchoolAdmissionScoreEntity> list,
                          @Param("operator") Long operator);

    /**
     * 查某年度已存在的业务键（用于区分本次是新增还是更新）
     *
     * @param year 年度
     * @return 「院校代码或名称|专业名称|年度」集合
     */
    List<String> selectKeysByYear(@Param("year") Integer year);

    /**
     * 取上一年度数据作为模板底稿；目标年度之前没有数据时退回最新年度
     *
     * @param year 目标导入年度
     * @return 模板行
     */
    List<EnrollmentSchoolAdmissionScoreImportRow> selectTemplateRows(@Param("year") Integer year);
}
