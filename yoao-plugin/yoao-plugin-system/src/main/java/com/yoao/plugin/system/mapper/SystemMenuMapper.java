package com.yoao.plugin.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yoao.plugin.system.entity.SystemMenu;
import org.apache.ibatis.annotations.Mapper;

/**
 * 菜单映射器。
 */
@Mapper
public interface SystemMenuMapper extends BaseMapper<SystemMenu> {
}

