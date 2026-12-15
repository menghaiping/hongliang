package com.yoao.plugin.hl.mapper.title;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.title.dto.CustomerVoteStatsPageDTO;
import com.yoao.plugin.hl.dto.title.dto.SurveyVotePageDTO;
import com.yoao.plugin.hl.dto.title.dto.UaPaperOrVoteListDTO;
import com.yoao.plugin.hl.entity.title.SurveyVoteDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

/**
 * <p>
 * 调研问卷表 Mapper 接口
 * </p>
 *
 * @author tdd
 * @since 2026-05-14
 */
@Mapper
public interface SurveyVoteMapper extends YoaoBaseMapper<SurveyVoteDO> {

    IPage<SurveyVotePageDTO> surveyVotePage(@Param("page") IPage<SurveyVotePageDTO> page, @Param("params") Map<String, Object> params);

    IPage<CustomerVoteStatsPageDTO> customerVoteStatsPage(@Param("page") IPage<CustomerVoteStatsPageDTO> page, @Param("params") Map<String, Object> params);

    SurveyVoteDO beginSurveyVote(@Param("surveyVoteVersionCode") String surveyVoteVersionCode);

    IPage<UaPaperOrVoteListDTO> uaSurveyVoteList(@Param("page") IPage<UaPaperOrVoteListDTO> page, @Param("params") Map<String, Object> params);
}
