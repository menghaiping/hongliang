package com.yoao.plugin.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yoao.plugin.system.entity.SystemOperationLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * systemoperationlog映射器。
 */
@Mapper
public interface SystemOperationLogMapper extends BaseMapper<SystemOperationLog> {
}

