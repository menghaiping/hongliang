package com.yoao.plugin.api.system.user;

public interface UserService {

    String syncUser(SyncUserRequest request);

    /**
     *
     * @param userCode
     * @param status 1启用，0 停用
     */
    void updateUserStatus(String userCode, Integer status);

    void delUser(String userCode);
}
