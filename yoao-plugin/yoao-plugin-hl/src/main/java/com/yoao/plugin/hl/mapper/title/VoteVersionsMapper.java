package com.yoao.plugin.hl.mapper.title;


import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.title.dto.AddTestVoteListDTO;
import com.yoao.plugin.hl.dto.title.dto.CheckVoteRecordDTO;
import com.yoao.plugin.hl.dto.title.dto.CustomerQuestionDTO;
import com.yoao.plugin.hl.entity.title.VoteVersionsDO;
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
public interface VoteVersionsMapper extends YoaoBaseMapper<VoteVersionsDO> {

    List<CheckVoteRecordDTO> checkVoteRecord(@Param("params") Map<String, Object> params);

    List<AddTestVoteListDTO> addTestVoteList(@Param("params") Map<String, Object> params);

    List<CustomerQuestionDTO> getCustomerVoteInfo(@Param("voteVersionsCode") String voteVersionsCode, @Param("customerCode") String customerCode);
}
