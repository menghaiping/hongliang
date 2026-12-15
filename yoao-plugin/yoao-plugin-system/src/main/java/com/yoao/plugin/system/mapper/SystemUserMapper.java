package com.yoao.plugin.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.plugin.system.dto.UserPageRequest;
import com.yoao.plugin.system.entity.SystemUser;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户映射器。
 */
@Mapper
public interface SystemUserMapper extends BaseMapper<SystemUser> {

    Page<SystemUser> selectUserPage(Page<SystemUser> page, @Param("req") UserPageRequest request);
}
