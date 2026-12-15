package com.yoao.plugin.hl.mapper.customer;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SeeyouCustomerBelongMapper {

    /**
     * 查询指定客户是否存在永久锁定的归属记录（返回数量，>0 表示已永久锁定）
     */
    int countPermanentlyLocked(@Param("customerCode") String customerCode);

    /**
     * 软删除指定客户的所有归属记录
     */
    int softDeleteByCustomerCode(@Param("customerCode") String customerCode, @Param("userId") Long userId);

    /**
     * 从订单归属同步客户归属
     */
    int insertFromOrderBelong(@Param("customerCode") String customerCode,
                              @Param("customerUserId") Long customerUserId,
                              @Param("belongs") List<CustomerBelongParam> belongs,
                              @Param("userId") Long userId);

    /**
     * 同步客户主表的所属校区字段
     */
    int syncCustomerBelongCampus(@Param("customerCode") String customerCode, @Param("orgCode") String orgCode);

    /**
     * 根据用户编码查询其所属机构编码(取最末级机构)
     */
    String selectOrgCodeByUserCode(@Param("userCode") String userCode);

    /**
     * 根据用户编码和校区编码查询机构编码：取最末级机构，校区匹配作为二级排序条件
     */
    String selectOrgCodeByUserCodeAndCampus(@Param("userCode") String userCode, @Param("campusCode") String campusCode);

    /**
     * 查询客户主表的所属校区编码
     */
    String selectCustomerCampus(@Param("customerCode") String customerCode);
}
