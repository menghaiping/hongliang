package com.yoao.plugin.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yoao.plugin.system.entity.SystemDict;
import org.apache.ibatis.annotations.Mapper;

/**
 * 字典映射器。
 */
@Mapper
public interface SystemDictMapper extends BaseMapper<SystemDict> {
}
