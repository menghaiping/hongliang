package com.yoao.plugin.hl.mapper.title;

import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.title.dto.TitleStatisticsInfoDTO;
import com.yoao.plugin.hl.dto.title.dto.VoteCustomerInfoDTO;
import com.yoao.plugin.hl.entity.title.PaperDtlDO;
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
public interface PaperDtlMapper extends YoaoBaseMapper<PaperDtlDO> {

    List<TitleStatisticsInfoDTO> getTitleStatisticsInfo(@Param("params") Map<Object, Object> params);

    List<VoteCustomerInfoDTO> checkVoteAnswerData(@Param("params") Map<String, Object> params);
}
