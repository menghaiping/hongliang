package com.yoao.plugin.hl.service.customer;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.exception.BizException;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.dto.customer.CustomerMessageSubscriptionPageRequest;
import com.yoao.plugin.hl.dto.customer.CustomerMessageSubscriptionSaveRequest;
import com.yoao.plugin.hl.entity.customer.CustomerMessageSubscription;
import com.yoao.plugin.hl.mapper.customer.CustomerMessageSubscriptionMapper;
import com.yoao.plugin.hl.vo.customer.CustomerMessageSubscriptionView;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CustomerMessageSubscriptionDomainService {

    @Autowired
    private CustomerMessageSubscriptionMapper customerMessageSubscriptionMapper;

    public PageResult<CustomerMessageSubscriptionView> page(long pageNum, long pageSize, CustomerMessageSubscriptionPageRequest request) {
        Page<CustomerMessageSubscription> page = new Page<CustomerMessageSubscription>(pageNum, pageSize);
        Page<CustomerMessageSubscription> result = customerMessageSubscriptionMapper.selectPage(page, buildPageWrapper(request));
        return new PageResult<CustomerMessageSubscriptionView>(result.getCurrent(), result.getSize(), result.getTotal(), toViews(result.getRecords()));
    }

    public CustomerMessageSubscriptionView getView(Long id) {
        return toView(requireById(id));
    }

    @Transactional
    public Boolean create(CustomerMessageSubscriptionSaveRequest request,
                                                  String customerCode,Long userId) {
        List<CustomerMessageSubscription> customerMessageSubscriptions = request.getMessageTypes()
                .stream().map(messageType -> {
                    CustomerMessageSubscription entity = new CustomerMessageSubscription();
                    entity.setCode(CodeGenerator.CUSTOMER_MESSAGE_SUBSCRIPTION_CODE.getCode());
                    entity.setCustomerCode(customerCode);
                    entity.setMessageType(messageType);
                    entity.setSendStatus(CommonConstant.NO);
                    entity.setCreateBy(userId);
                    return entity;
                }).collect(Collectors.toList());
        customerMessageSubscriptionMapper.insertBatch(customerMessageSubscriptions);
        return Boolean.TRUE;
    }

    @Transactional
    public CustomerMessageSubscriptionView update(Long id, CustomerMessageSubscriptionSaveRequest request) {
        CustomerMessageSubscription entity = requireById(id);
        BeanUtils.copyProperties(request, entity, "id");
        customerMessageSubscriptionMapper.updateById(entity);
        return getView(id);
    }

    @Transactional
    public void delete(Long id) {
        requireById(id);
        customerMessageSubscriptionMapper.deleteById(id);
    }

    private LambdaQueryWrapper<CustomerMessageSubscription> buildPageWrapper(CustomerMessageSubscriptionPageRequest request) {
        LambdaQueryWrapper<CustomerMessageSubscription> wrapper = new LambdaQueryWrapper<CustomerMessageSubscription>();
        wrapper.like(StringUtils.hasText(request.getCode()), CustomerMessageSubscription::getCode, request.getCode());
        wrapper.like(StringUtils.hasText(request.getCustomerCode()), CustomerMessageSubscription::getCustomerCode, request.getCustomerCode());
        wrapper.like(StringUtils.hasText(request.getMessageType()), CustomerMessageSubscription::getMessageType, request.getMessageType());
        wrapper.like(StringUtils.hasText(request.getSendStatus()), CustomerMessageSubscription::getSendStatus, request.getSendStatus());
        wrapper.orderByDesc(CustomerMessageSubscription::getId);
        return wrapper;
    }

    private CustomerMessageSubscription requireById(Long id) {
        CustomerMessageSubscription entity = customerMessageSubscriptionMapper.selectById(id);
        if (entity == null) {
            throw new BizException("客户消息订阅表不存在");
        }
        return entity;
    }

    private List<CustomerMessageSubscriptionView> toViews(List<CustomerMessageSubscription> entities) {
        List<CustomerMessageSubscriptionView> views = new ArrayList<CustomerMessageSubscriptionView>();
        for (CustomerMessageSubscription entity : entities) {
            views.add(toView(entity));
        }
        return views;
    }

    private CustomerMessageSubscriptionView toView(CustomerMessageSubscription entity) {
        CustomerMessageSubscriptionView view = new CustomerMessageSubscriptionView();
        BeanUtils.copyProperties(entity, view);
        return view;
    }

    public Map<String, List<CustomerMessageSubscription>> getCustomerMessageSubscription(List<String> customerCodes,
                                                                                    String messageType) {
        List<CustomerMessageSubscription> customerMessageSubscriptions = customerMessageSubscriptionMapper.selectList(new LambdaQueryWrapper<CustomerMessageSubscription>()
                .in(CustomerMessageSubscription::getCustomerCode, customerCodes)
                .eq(CustomerMessageSubscription::getMessageType, messageType)
                .eq(CustomerMessageSubscription::getSendStatus, CommonConstant.NO));
        if (CollectionUtils.isEmpty(customerMessageSubscriptions)) {
            return Collections.emptyMap();
        }
        return customerMessageSubscriptions.stream()
                .collect(Collectors.groupingBy(CustomerMessageSubscription::getCustomerCode));
    }

    public Boolean updateCustomerMessageSubscriptionStatus(List<String> codes,
                                                            Long userId){
        if(CollectionUtils.isEmpty(codes)){
            return Boolean.FALSE;
        }
        LambdaUpdateWrapper<CustomerMessageSubscription> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(CustomerMessageSubscription::getSendStatus, CommonConstant.YES);
        updateWrapper.eq(CustomerMessageSubscription::getSendStatus, CommonConstant.NO);
        updateWrapper.in(CustomerMessageSubscription::getCode, codes);
        updateWrapper.set(CustomerMessageSubscription::getUpdateBy,userId);
        updateWrapper.set(CustomerMessageSubscription::getUpdateTime,LocalDateTime.now());
        return customerMessageSubscriptionMapper.update(updateWrapper)>0;
    }
}
