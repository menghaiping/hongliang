package com.yoao.plugin.hl.mapper.title;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.title.dto.BackgroundPushDtlPageDTO;
import com.yoao.plugin.hl.entity.title.BackgroundPushDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

/**
 * <p>
 * 题库试卷和问卷后台推送 Mapper 接口
 * </p>
 *
 * @author tdd
 * @since 2025-04-07
 */
@Mapper
public interface BackgroundPushMapper extends YoaoBaseMapper<BackgroundPushDO> {

    IPage<BackgroundPushDtlPageDTO> backgroundPushDtlPage(@Param("page") IPage<BackgroundPushDtlPageDTO> page, @Param("params") Map<String, Object> params);
}
