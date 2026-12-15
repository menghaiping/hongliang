package com.yoao.plugin.customer.service.customer;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.common.PageResult;
import com.yoao.plugin.customer.dto.customer.CustomerAddressPageRequest;
import com.yoao.plugin.customer.dto.customer.CustomerAddressSaveRequest;
import com.yoao.plugin.customer.entity.CustomerAddress;
import com.yoao.plugin.customer.mapper.CustomerAddressMapper;
import com.yoao.plugin.customer.vo.customer.CustomerAddressView;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CustomerAddressDomainService {

    @Autowired
    private CustomerAddressMapper customeraddressmapper;

    public PageResult<CustomerAddressView> page(long pageNum, long pageSize, CustomerAddressPageRequest request) {
        Page<CustomerAddress> page = new Page<CustomerAddress>(pageNum, pageSize);
        Page<CustomerAddress> result = customeraddressmapper.selectPage(page, buildPageWrapper(request));
        return new PageResult<CustomerAddressView>(result.getCurrent(), result.getSize(), result.getTotal(), toViews(result.getRecords()));
    }

    public CustomerAddressView getView(Long id) {
        return toView(requireById(id));
    }

    @Transactional
    public CustomerAddressView create(CustomerAddressSaveRequest request) {
        CustomerAddress entity = new CustomerAddress();
        BeanUtils.copyProperties(request, entity);
        customeraddressmapper.insert(entity);
        return getView(entity.getId());
    }

    @Transactional
    public CustomerAddressView update(Long id, CustomerAddressSaveRequest request) {
        CustomerAddress entity = requireById(id);
        BeanUtils.copyProperties(request, entity, "id");
        customeraddressmapper.updateById(entity);
        return getView(id);
    }

    @Transactional
    public void delete(Long id) {
        requireById(id);
        customeraddressmapper.deleteById(id);
    }

    public List<CustomerAddressView> listByCustomerCode(String customerCode) {
        LambdaQueryWrapper<CustomerAddress> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerAddress::getCustomerCode, customerCode);
        wrapper.orderByDesc(CustomerAddress::getIsDefault);
        wrapper.orderByDesc(CustomerAddress::getId);
        return toViews(customeraddressmapper.selectList(wrapper));
    }

    private LambdaQueryWrapper<CustomerAddress> buildPageWrapper(CustomerAddressPageRequest request) {
        LambdaQueryWrapper<CustomerAddress> wrapper = new LambdaQueryWrapper<CustomerAddress>();
        wrapper.like(StringUtils.hasText(request.getCode()), CustomerAddress::getCode, request.getCode());
        wrapper.eq(request.getCustomerUserId() != null, CustomerAddress::getCustomerUserId, request.getCustomerUserId());
        wrapper.like(StringUtils.hasText(request.getCustomerCode()), CustomerAddress::getCustomerCode, request.getCustomerCode());
        wrapper.like(StringUtils.hasText(request.getContactName()), CustomerAddress::getContactName, request.getContactName());
        wrapper.like(StringUtils.hasText(request.getMobileAreaEncode()), CustomerAddress::getMobileAreaEncode, request.getMobileAreaEncode());
        wrapper.like(StringUtils.hasText(request.getCountryName()), CustomerAddress::getCountryName, request.getCountryName());
        wrapper.like(StringUtils.hasText(request.getCountryCode()), CustomerAddress::getCountryCode, request.getCountryCode());
        wrapper.like(StringUtils.hasText(request.getProvinceName()), CustomerAddress::getProvinceName, request.getProvinceName());
        wrapper.like(StringUtils.hasText(request.getProvinceCode()), CustomerAddress::getProvinceCode, request.getProvinceCode());
        wrapper.like(StringUtils.hasText(request.getCityName()), CustomerAddress::getCityName, request.getCityName());
        wrapper.like(StringUtils.hasText(request.getCityCode()), CustomerAddress::getCityCode, request.getCityCode());
        wrapper.like(StringUtils.hasText(request.getDistrictName()), CustomerAddress::getDistrictName, request.getDistrictName());
        wrapper.like(StringUtils.hasText(request.getDistrictCode()), CustomerAddress::getDistrictCode, request.getDistrictCode());
        wrapper.like(StringUtils.hasText(request.getContactMobile()), CustomerAddress::getContactMobile, request.getContactMobile());
        wrapper.like(StringUtils.hasText(request.getAddress()), CustomerAddress::getAddress, request.getAddress());
        wrapper.like(StringUtils.hasText(request.getPostalCode()), CustomerAddress::getPostalCode, request.getPostalCode());
        wrapper.like(StringUtils.hasText(request.getIsDefault()), CustomerAddress::getIsDefault, request.getIsDefault());
        wrapper.orderByDesc(CustomerAddress::getId);
        return wrapper;
    }

    private CustomerAddress requireById(Long id) {
        CustomerAddress entity = customeraddressmapper.selectById(id);
        if (entity == null) {
            throw new BizException("客户地址信息表不存在");
        }
        return entity;
    }

    private List<CustomerAddressView> toViews(List<CustomerAddress> entities) {
        List<CustomerAddressView> views = new ArrayList<CustomerAddressView>();
        for (CustomerAddress entity : entities) {
            views.add(toView(entity));
        }
        return views;
    }

    private CustomerAddressView toView(CustomerAddress entity) {
        CustomerAddressView view = new CustomerAddressView();
        BeanUtils.copyProperties(entity, view);
        return view;
    }
}
