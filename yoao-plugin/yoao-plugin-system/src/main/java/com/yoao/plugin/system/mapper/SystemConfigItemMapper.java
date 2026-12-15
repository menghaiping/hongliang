package com.yoao.plugin.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yoao.plugin.system.entity.SystemConfigItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 配置项映射器。
 */
@Mapper
public interface SystemConfigItemMapper extends BaseMapper<SystemConfigItem> {
}
