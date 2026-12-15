package com.yoao.plugin.hl.mapper.title;


import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.title.dto.RecommendStudyDTO;
import com.yoao.plugin.hl.entity.title.RecommendStudyDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 推荐学习 Mapper 接口
 * </p>
 *
 * @author tdd
 * @since 2024-12-25
 */
@Mapper
public interface RecommendStudyMapper extends YoaoBaseMapper<RecommendStudyDO> {

    List<RecommendStudyDTO> recommendStudyDtl(@Param("params") Map<String, Object> params);
}
