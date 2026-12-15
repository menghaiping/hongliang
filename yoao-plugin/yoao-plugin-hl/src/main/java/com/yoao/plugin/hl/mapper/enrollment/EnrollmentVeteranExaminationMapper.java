package com.yoao.plugin.hl.mapper.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentVeteranExaminationImportRow;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentVeteranExaminationEntity;
import com.yoao.plugin.hl.vo.enrollment.VeteranExamRow;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 退役士兵考查 Mapper 接口
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
public interface EnrollmentVeteranExaminationMapper extends YoaoBaseMapper<EnrollmentVeteranExaminationEntity> {

    /**
     * 分页查询退役士兵考查列表
     *
     * @param page   分页参数
     * @param params 查询条件
     * @return 分页结果
     */
    IPage<EnrollmentVeteranExaminationEntity> getVeteranExaminationPage(@Param("page") IPage<EnrollmentVeteranExaminationEntity> page,
                                                                         @Param("params") Map<String, Object> params);

    /**
     * 查询考查类别列表（用于筛选）
     *
     * @param year 年份
     * @return 考查类别列表
     */
    List<String> getExaminationCategoryList(@Param("year") Integer year);

    /**
     * 查询院校名称列表（用于自动补全）
     *
     * @param schoolName 院校名称
     * @return 院校名称列表
     */
    List<String> getSchoolNameList(@Param("schoolName") String schoolName);

    /**
     * 查询专业名称列表（用于自动补全）
     *
     * @param majorName 专业名称
     * @return 专业名称列表
     */
    List<String> getMajorNameList(@Param("majorName") String majorName);

    /**
     * 查询退役士兵考查统计
     *
     * @param params 查询条件
     * @return 统计结果
     */
    Map<String, Object> getVeteranExaminationStatistics(@Param("params") Map<String, Object> params);

    /**
     * 查询该专业（归一基名后）有数据的年度
     *
     * @param majorName 专业基名
     * @return 年度列表，倒序
     */
    List<Integer> getVeteranYearsByMajor(@Param("majorName") String majorName);

    /**
     * 查询某年度某专业基名的全部考查行
     *
     * @param majorName 专业基名
     * @param year      年度
     * @return 考查行
     */
    List<VeteranExamRow> getVeteranExamRows(@Param("majorName") String majorName, @Param("year") Integer year);

    /**
     * 查询院校字典（牵头高校只有名称，代码与性质要回字典补）
     *
     * @param schoolName 院校名称
     * @return 院校信息
     */
    VeteranExamRow getVeteranSchoolDict(@Param("schoolName") String schoolName);

    /**
     * 查询考查方案文档链接
     *
     * @param year 年度
     * @return 下载链接
     */
    String getExamPlanUrl(@Param("year") Integer year);

    /**
     * 导入时批量 upsert：按 (年度, 院校代码, 专业名称, 考查类别代码) 唯一键覆盖，重复导入幂等
     *
     * @param list     待写入的考查行
     * @param operator 操作人ID
     * @return 影响行数
     */
    int upsertImportBatch(@Param("list") List<EnrollmentVeteranExaminationEntity> list,
                          @Param("operator") Long operator);

    /**
     * 查某年度已存在的业务键（用于区分本次是新增还是更新）
     *
     * @param year 年度
     * @return 「年度|院校代码|专业名称|考查类别代码」集合
     */
    List<String> selectKeysByYear(@Param("year") Integer year);

    /**
     * 取上一年度数据作为模板底稿；目标年度之前没有数据时退回最新年度
     *
     * @param year 目标导入年度
     * @return 模板行
     */
    List<EnrollmentVeteranExaminationImportRow> selectTemplateRows(@Param("year") Integer year);
}
