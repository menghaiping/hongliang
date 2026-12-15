package com.yoao.plugin.hl.mapper.title;

import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.title.dto.OptionScoreInfoDTO;
import com.yoao.plugin.hl.entity.title.SurveyVoteCustomerAnswerDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 客户调研问卷题目答案表 Mapper 接口
 * </p>
 *
 * @author tdd
 * @since 2026-05-21
 */
@Mapper
public interface SurveyVoteCustomerAnswerMapper extends YoaoBaseMapper<SurveyVoteCustomerAnswerDO> {

    List<OptionScoreInfoDTO> getOptionScoreInfo(@Param("surveyVoteCustomerCode") String surveyVoteCustomerCode);
}
