package com.yoao.plugin.api.system;

import java.util.List;

public interface ApiUserService {

    /**
     * 批量查询用户信息（编码 + 姓名）
     *
     * @param userCodes 用户编码集合
     * @return 用户信息列表
     */
    List<SystemUserDTO> getUserInfo(List<String> userCodes);

    /**
     * 查询所有启用状态（status=1）的用户
     *
     * @return 用户信息列表
     */
    List<SystemUserDTO> listEnabledUsers();

    /**
     * 批量查询用户信息
     *
     * @param userIds
     * @return 用户信息列表
     */
    List<SystemUserDTO> getUserInfoByUserIds(List<Long> userIds);
}
