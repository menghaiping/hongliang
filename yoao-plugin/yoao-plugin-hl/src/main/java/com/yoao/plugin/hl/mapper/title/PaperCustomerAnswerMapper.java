package com.yoao.plugin.hl.mapper.title;

import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.title.dto.CheckPaperCustomerInfoDTO;
import com.yoao.plugin.hl.entity.title.PaperCustomerAnswerDO;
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
public interface PaperCustomerAnswerMapper extends YoaoBaseMapper<PaperCustomerAnswerDO> {

    List<CheckPaperCustomerInfoDTO> myAnswerCard(@Param("params") Map<String, Object> params);
}
