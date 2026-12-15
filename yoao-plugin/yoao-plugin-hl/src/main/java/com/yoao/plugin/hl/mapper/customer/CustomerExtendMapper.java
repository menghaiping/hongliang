package com.yoao.plugin.hl.mapper.customer;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.customer.CustomerExtend;
import com.yoao.plugin.hl.vo.customer.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface CustomerExtendMapper extends YoaoBaseMapper<CustomerExtend> {

    CustomerDetailView getDetailById(@Param("id") Long id);

    CustomerInfoView getCustomerInfoByCustomerCode(@Param("customerCode") String customerCode);

    List<CustomerInfoView> getCustomerInfoByCodes(@Param("customerCodes") List<String> customerCodes);

    String getCustomerCode(@Param("customerUserId") Long customerUserId);

    Page<CustomerPageView> selectStudentPage(@Param("page") Page<CustomerPageView> page,
                                             @Param("params")Map<String, Object>  params);


    List<CustomerPageView> selectCustomerList(@Param("params")Map<String, Object>  params);

}
