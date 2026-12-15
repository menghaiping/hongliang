package com.yoao.plugin.hl.mapper.title;

import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.title.dto.CustomerSurveyVoteDtlDTO;
import com.yoao.plugin.hl.entity.title.SurveyVoteCustomerDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 客户调研问卷 Mapper 接口
 * </p>
 *
 * @author tdd
 * @since 2026-05-21
 */
@Mapper
public interface SurveyVoteCustomerMapper extends YoaoBaseMapper<SurveyVoteCustomerDO> {

    CustomerSurveyVoteDtlDTO customerSurveyVoteDtl(@Param("code") String surveyVoteCustomerCode);

}
