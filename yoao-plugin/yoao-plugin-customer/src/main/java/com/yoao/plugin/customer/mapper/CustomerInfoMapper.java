package com.yoao.plugin.customer.mapper;

import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.customer.entity.CustomerInfo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CustomerInfoMapper extends YoaoBaseMapper<CustomerInfo> {
}
