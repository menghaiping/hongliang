package com.yoao.plugin.api.system.customerUser;

import java.util.List;

public interface CustomerUserService {

    /**
     * 根据客户用户ID列表获取客户用户信息
     *
     * @param ids 客户用户ID列表
     * @return 客户用户信息列表
     */
    List<CustomerUserInfoDTO> getCustomerUserInfoByIds(List<Long> ids);

}
