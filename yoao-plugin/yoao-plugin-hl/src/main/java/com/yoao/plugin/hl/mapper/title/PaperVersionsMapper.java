package com.yoao.plugin.hl.mapper.title;

import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.title.dto.BackgroundPushDTO;
import com.yoao.plugin.hl.entity.title.PaperVersionsDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author tdd
 * @since 2024-01-17
 */
@Mapper
public interface PaperVersionsMapper extends YoaoBaseMapper<PaperVersionsDO> {

    BackgroundPushDTO backgroundPush(@Param("versionsCode") String versionsCode);
}
