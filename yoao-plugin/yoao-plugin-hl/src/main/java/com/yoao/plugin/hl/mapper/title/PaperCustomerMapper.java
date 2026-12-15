package com.yoao.plugin.hl.mapper.title;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.title.dto.*;
import com.yoao.plugin.hl.dto.title.req.UaSubjectStatisticsReq;
import com.yoao.plugin.hl.entity.title.PaperCustomerDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author tdd
 * @since 2023-12-19
 */
@Mapper
public interface PaperCustomerMapper extends YoaoBaseMapper<PaperCustomerDO> {

    IPage<CheckAnswerGradeDTO> checkAnswerGrade(@Param("page") IPage<CheckAnswerGradeDTO> page, @Param("params") Map<String, Object> params);

    List<AnswerPaperDetailDTO> getAnswerPaperDetail(@Param("params") Map<String, Object> params);

    List<ExportAnswerGradeDTO> exportAnswerGrade(@Param("params") Map<String, Object> params);

    IPage<CheckVoteAnswerDataDTO> checkVoteAnswerData(@Param("page") IPage<CheckVoteAnswerDataDTO> page, @Param("params") Map<String, Object> params);

    IPage<CheckVoteQuestionDataDTO> checkVoteQuestionData(@Param("page") IPage<CheckVoteQuestionDataDTO> page, @Param("params") Map<String, Object> params);

    IPage<VoteRecordDTO> voteRecord(@Param("page") IPage<VoteRecordDTO> page, @Param("params") Map<String, Object> params);

    List<CheckVoteAnswerDataDTO> getCheckVoteAnswerData(@Param("params") Map<String, Object> params);

    IPage<TestRecordDTO> testRecord(@Param("page") IPage<TestRecordDTO> page, @Param("params") Map<String, Object> params);

    IPage<PersonalRankingListDTO> personalRankingList(@Param("page") IPage<PersonalRankingListDTO> page, @Param("params") Map<String, Object> params);

    List<CheckCustomerAnsweredDTO> checkCustomerAnswered(@Param("params") Map<String, Object> params);

    List<GroupRankingListDTO> groupRankingList(@Param("versionsCode") String versionsCode, @Param("offlineLessonCode") String offlineLessonCode, @Param("customerCodes") List<String> customerCodes);

    List<CustomerTestDTO> customerTest(@Param("customerCodes") List<String> customerCodes);

    /**
     * 统计客户"试卷测评"已提交的答题次数（不含未提交）
     *
     * @param customerCode 客户编码
     * @return 已提交的答题次数
     */
    Integer countSubmittedTestByCustomer(@Param("customerCode") String customerCode);

    /**
     * 我的测评列表：客户已提交的试卷/问卷、调研问卷
     *
     * @param page   分页
     * @param params 查询条件（customerCode、belongGroup、paperOrSurveyVoteName）
     * @return 测评记录列表
     */
    IPage<UaMyEvaluationDTO> uaMyEvaluationList(@Param("page") IPage<UaMyEvaluationDTO> page, @Param("params") Map<String, Object> params);

    /**
     * 学科测评统计：学科下所有已提交的答题人次与平均分
     *
     * @param params 查询条件（belongGroup、paperOrSurveyVoteName）
     * @return 答题人次与平均分
     */
    UaSubjectStatisticsDTO uaSubjectStatistics(@Param("params") UaSubjectStatisticsReq params);
}
