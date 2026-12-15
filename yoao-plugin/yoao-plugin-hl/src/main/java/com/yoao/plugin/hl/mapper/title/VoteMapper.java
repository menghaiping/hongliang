package com.yoao.plugin.hl.mapper.title;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.title.dto.RelevancePaperOrVoteInfoDTO;
import com.yoao.plugin.hl.dto.title.dto.VotePageDTO;
import com.yoao.plugin.hl.entity.title.VoteDO;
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
 * @since 2024-01-24
 */
@Mapper
public interface VoteMapper extends YoaoBaseMapper<VoteDO> {

    IPage<VotePageDTO> votePage(@Param("page") IPage<VotePageDTO> page, @Param("params") Map<String, Object> params);

    List<RelevancePaperOrVoteInfoDTO> getRelevanceVoteInfo(@Param("params") Map<String, Object> params);

    void timedUpdateVoteStatus();

}
