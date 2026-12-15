package com.yoao.plugin.hl.mapper.title;

import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.title.dto.RelevancePaperOrVoteInfoDTO;
import com.yoao.plugin.hl.entity.title.SurveyVoteVersionsDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 调研问卷版本表 Mapper 接口
 * </p>
 *
 * @author tdd
 * @since 2026-05-14
 */
@Mapper
public interface SurveyVoteVersionsMapper extends YoaoBaseMapper<SurveyVoteVersionsDO> {

    List<RelevancePaperOrVoteInfoDTO> getRelevanceVoteInfo(@Param("params") Map<String, Object> params);
}
