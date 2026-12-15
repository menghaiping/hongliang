package com.yoao.plugin.customer.service.customer;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.common.PageResult;
import com.yoao.plugin.customer.dto.customer.CustomerInfoPageRequest;
import com.yoao.plugin.customer.dto.customer.CustomerInfoSaveRequest;
import com.yoao.plugin.customer.entity.CustomerInfo;
import com.yoao.plugin.customer.mapper.CustomerInfoMapper;
import com.yoao.plugin.customer.vo.customer.CustomerInfoView;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CustomerInfoDomainService {

    @Autowired
    private CustomerInfoMapper customerinfomapper;

    public PageResult<CustomerInfoView> page(long pageNum, long pageSize, CustomerInfoPageRequest request) {
        Page<CustomerInfo> page = new Page<CustomerInfo>(pageNum, pageSize);
        Page<CustomerInfo> result = customerinfomapper.selectPage(page, buildPageWrapper(request));
        return new PageResult<CustomerInfoView>(result.getCurrent(), result.getSize(), result.getTotal(), toViews(result.getRecords()));
    }

    public CustomerInfoView getView(Long id) {
        return toView(requireById(id));
    }

    @Transactional
    public CustomerInfoView create(CustomerInfoSaveRequest request) {
        CustomerInfo entity = new CustomerInfo();
        BeanUtils.copyProperties(request, entity);
        customerinfomapper.insert(entity);
        return getView(entity.getId());
    }

    @Transactional
    public CustomerInfoView update(Long id, CustomerInfoSaveRequest request) {
        CustomerInfo entity = requireById(id);
        BeanUtils.copyProperties(request, entity, "id");
        customerinfomapper.updateById(entity);
        return getView(id);
    }

    @Transactional
    public void delete(Long id) {
        requireById(id);
        customerinfomapper.deleteById(id);
    }

    private LambdaQueryWrapper<CustomerInfo> buildPageWrapper(CustomerInfoPageRequest request) {
        LambdaQueryWrapper<CustomerInfo> wrapper = new LambdaQueryWrapper<CustomerInfo>();
        wrapper.like(StringUtils.hasText(request.getCode()), CustomerInfo::getCode, request.getCode());
        wrapper.like(StringUtils.hasText(request.getCountry()), CustomerInfo::getCountry, request.getCountry());
        wrapper.like(StringUtils.hasText(request.getProvince()), CustomerInfo::getProvince, request.getProvince());
        wrapper.like(StringUtils.hasText(request.getCity()), CustomerInfo::getCity, request.getCity());
        wrapper.like(StringUtils.hasText(request.getDistrict()), CustomerInfo::getDistrict, request.getDistrict());
        wrapper.like(StringUtils.hasText(request.getDetailAddress()), CustomerInfo::getDetailAddress, request.getDetailAddress());
        wrapper.like(StringUtils.hasText(request.getCustomerCode()), CustomerInfo::getCustomerCode, request.getCustomerCode());
        wrapper.orderByDesc(CustomerInfo::getId);
        return wrapper;
    }

    private CustomerInfo requireById(Long id) {
        CustomerInfo entity = customerinfomapper.selectById(id);
        if (entity == null) {
            throw new BizException("客户信息表不存在");
        }
        return entity;
    }

    private List<CustomerInfoView> toViews(List<CustomerInfo> entities) {
        List<CustomerInfoView> views = new ArrayList<CustomerInfoView>();
        for (CustomerInfo entity : entities) {
            views.add(toView(entity));
        }
        return views;
    }

    private CustomerInfoView toView(CustomerInfo entity) {
        CustomerInfoView view = new CustomerInfoView();
        BeanUtils.copyProperties(entity, view);
        return view;
    }
}
