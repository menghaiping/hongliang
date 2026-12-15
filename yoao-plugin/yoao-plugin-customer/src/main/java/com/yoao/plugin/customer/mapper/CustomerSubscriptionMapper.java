package com.yoao.plugin.customer.mapper;

import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.customer.entity.CustomerSubscription;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CustomerSubscriptionMapper extends YoaoBaseMapper<CustomerSubscription> {
}
