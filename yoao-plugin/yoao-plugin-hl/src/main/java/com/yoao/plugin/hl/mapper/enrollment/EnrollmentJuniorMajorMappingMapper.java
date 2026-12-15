package com.yoao.plugin.hl.mapper.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentJuniorMajorMappingImportRow;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentJuniorMajorMappingEntity;
import com.yoao.plugin.hl.vo.enrollment.SchoolMajorRow;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 专科→本科专业对照映射 Mapper 接口
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
public interface EnrollmentJuniorMajorMappingMapper extends YoaoBaseMapper<EnrollmentJuniorMajorMappingEntity> {

    /**
     * 分页查询专科专业可报考的本科专业列表
     *
     * @param page   分页参数
     * @param params 查询条件
     * @return 分页结果
     */
    IPage<EnrollmentJuniorMajorMappingEntity> getJuniorMajorMappingPage(@Param("page") IPage<EnrollmentJuniorMajorMappingEntity> page,
                                                                         @Param("params") Map<String, Object> params);

    /**
     * 查询专科专业名称列表（用于自动补全）
     *
     * @param juniorName 专科专业名称
     * @return 专科专业名称列表
     */
    List<String> getJuniorNameList(@Param("juniorName") String juniorName);

    /**
     * 查询本科专业名称列表（用于自动补全）
     *
     * @param majorName 本科专业名称
     * @return 本科专业名称列表
     */
    List<String> getMajorNameList(@Param("majorName") String majorName);

    /**
     * 查询专科专业候选（代码+名称，用于表单联动回填代码）
     *
     * @param keyword 专业名称关键字
     * @param year    年份，同名跨年换国标码时按年份取码；为空则跨年度取最近年度
     * @return 候选列表，元素含 code / name
     */
    List<Map<String, Object>> getJuniorOptions(@Param("keyword") String keyword, @Param("year") Integer year);

    /**
     * 查询本科专业候选（代码+名称，用于表单联动回填代码）
     *
     * @param keyword 专业名称关键字
     * @param year    年份，同名跨年换国标码时按年份取码；为空则跨年度取最近年度
     * @return 候选列表，元素含 code / name
     */
    List<Map<String, Object>> getMajorOptions(@Param("keyword") String keyword, @Param("year") Integer year);

    /**
     * 取对照表最大年度；传 juniorName 时取该专科专业有对照数据的最大年度（年度降级用）
     *
     * @param juniorName 专科专业名称，可为空
     * @return 年度，无数据返回 null
     */
    Integer getLatestMappingYear(@Param("juniorName") String juniorName);

    /**
     * 查询专科专业在指定年度可报考的本科专业（按 major_code 去重，避免同一专科新旧国标码并存导致重复出行）
     *
     * @param juniorName 专科专业名称（精确或前缀匹配）
     * @param year       年度
     * @return 本科专业列表
     */
    List<EnrollmentJuniorMajorMappingEntity> getFilterMajorList(@Param("juniorName") String juniorName,
                                                               @Param("year") Integer year);

    /**
     * 按招考专业代号批量查询省控线（enrollment_score_line.major_code 存的是 A8/48 这类招考代号）
     *
     * @param enrollCodes 招考专业代号集合
     * @param year        省控线年度
     * @return 元素含 code / name / score
     */
    List<Map<String, Object>> getScoreLineByEnrollCodes(@Param("enrollCodes") List<String> enrollCodes,
                                                        @Param("year") Integer year);

    /**
     * 按国标码批量查询招生院校扁平行；院校性质缺失时在 SQL 内回退院校字典，城市缺失时回退院校字典 location
     *
     * @param majorCodes 本科专业国标码集合
     * @param years      年度集合（报考年度 + 上一年度，用于同比）
     * @return 扁平行列表
     */
    List<SchoolMajorRow> getSchoolMajorRows(@Param("majorCodes") List<String> majorCodes,
                                            @Param("years") List<Integer> years);

    /**
     * 导入时批量 upsert：按 (年度, 专科专业代码, 本科专业代码) 唯一键覆盖，重复导入幂等
     *
     * @param list     待写入的对照行
     * @param operator 操作人ID
     * @return 影响行数
     */
    int upsertImportBatch(@Param("list") List<EnrollmentJuniorMajorMappingEntity> list,
                          @Param("operator") Long operator);

    /**
     * 查某年度已存在的业务键（用于区分本次是新增还是更新）
     *
     * @param year 年度
     * @return 「年度|专科专业代码|本科专业代码」集合
     */
    List<String> selectKeysByYear(@Param("year") Integer year);

    /**
     * 取上一年度数据作为模板底稿；目标年度之前没有数据时退回最新年度
     *
     * @param year 目标导入年度
     * @return 模板行
     */
    List<EnrollmentJuniorMajorMappingImportRow> selectTemplateRows(@Param("year") Integer year);
}
