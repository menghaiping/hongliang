package com.yoao.plugin.customer.mapper;

import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.customer.entity.CustomerAddress;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CustomerAddressMapper extends YoaoBaseMapper<CustomerAddress> {
}
