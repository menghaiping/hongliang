package com.yoao.plugin.customer.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.boot.permission.annotation.DataPermission;
import com.yoao.plugin.customer.entity.Customer;
import com.yoao.plugin.customer.vo.customer.CustomerDetailView;
import com.yoao.plugin.customer.vo.customer.CustomerView;
import com.yoao.plugin.customer.vo.mobile.MobileCustomerReferralView;
import com.yoao.plugin.customer.vo.mobile.MobileMyCustomerView;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface CustomerMapper extends YoaoBaseMapper<Customer> {

    Page<CustomerView> getCustomerPage(@Param("page") Page<Customer> page,@Param("params") Map<String,Object>  params);

    CustomerDetailView getDetailById(@Param("id")Long id);

    /**
     * CRM客户分页查询（数据权限直接校验客户所属校区）。
     * 使用 /*DATA_PERMISSION*​/ 占位符注入权限条件到 cc.belong_campus 字段，
     * 通过 sys_org 组织树匹配实现校区级数据隔离。
     */
    Page<Customer> pageCrmCustomers(@Param("page") Page<Customer> page, @Param("req") Map<String, Object> req);

    /**
     * 公海池客户列表查询（无分页、无数据权限），用于批量分配。
     */
    List<Customer> selectPoolCustomerList(@Param("req") Map<String, Object> req);


    /**
     * 移动端-我的客户分页查询。
     * 通过 crm_customer_belong 关联归属员工，按注册时间倒序 + 姓名首字母排序。
     */
    Page<MobileMyCustomerView> pageMyCustomers(@Param("page") Page<MobileMyCustomerView> page,
                                                @Param("params") Map<String, Object> params);

    /**
     * 移动端-我的客户各阶段数量统计。
     */
    List<Map<String, Object>> countMyCustomersByStage(@Param("params") Map<String, Object> params);


    /**
     * 移动端-我的客户（推广拉新）分页查询。
     * 通过 crm_customer_share_record.direct_sharer_code 查询当前客户直接推荐的客户，
     * 关联 crm_customer 获取客户信息，子查询聚合消费统计。
     */
    Page<MobileCustomerReferralView> pageMyReferrals(@Param("page") Page<MobileCustomerReferralView> page,
                                                      @Param("params") Map<String, Object> params);

    /**
     * 移动端-我的客户（推广拉新）总数统计。
     */
    Long countMyReferrals(@Param("params") Map<String, Object> params);

}

