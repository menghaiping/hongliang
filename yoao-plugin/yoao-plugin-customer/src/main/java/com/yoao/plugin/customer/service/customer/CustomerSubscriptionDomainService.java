package com.yoao.plugin.customer.service.customer;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.PageResult;
import com.yoao.plugin.customer.dto.customer.CustomerSubscriptionSaveRequest;
import com.yoao.plugin.customer.entity.Customer;
import com.yoao.plugin.customer.entity.CustomerSubscription;
import com.yoao.plugin.customer.mapper.CustomerSubscriptionMapper;
import com.yoao.plugin.customer.vo.customer.CustomerSubscriptionView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerSubscriptionDomainService {

    @Autowired
    private CustomerSubscriptionMapper customerSubscriptionMapper;

    @Autowired
    private CustomerDomainService customerDomainService;

    public PageResult<CustomerSubscriptionView> page(long pageNum,
                                                     long pageSize,
                                                     String customerCode,
                                                     String provider,
                                                     String platform,
                                                     String source,
                                                     String openid,
                                                     String unionId,
                                                     String phoneNumber) {
        Page<CustomerSubscription> page = new Page<CustomerSubscription>(pageNum, pageSize);
        Page<CustomerSubscription> result = customerSubscriptionMapper.selectPage(page, new LambdaQueryWrapper<CustomerSubscription>()
                .eq(hasText(customerCode), CustomerSubscription::getCustomerCode, trimToNull(customerCode))
                .eq(hasText(provider), CustomerSubscription::getProvider, trimToNull(provider))
                .eq(hasText(platform), CustomerSubscription::getPlatform, trimToNull(platform))
                .eq(hasText(source), CustomerSubscription::getSource, trimToNull(source))
                .eq(hasText(openid), CustomerSubscription::getOpenid, trimToNull(openid))
                .eq(hasText(unionId), CustomerSubscription::getUnionId, trimToNull(unionId))
                .eq(hasText(phoneNumber), CustomerSubscription::getPhoneNumber, trimToNull(phoneNumber))
                .orderByDesc(CustomerSubscription::getId));
        return new PageResult<CustomerSubscriptionView>(result.getCurrent(), result.getSize(), result.getTotal(), buildViews(result.getRecords()));
    }

    public CustomerSubscriptionView getView(Long id) {
        return buildViews(Collections.singletonList(requireById(id))).get(0);
    }

    public CustomerSubscription getById(Long id) {
        return id == null ? null : customerSubscriptionMapper.selectById(id);
    }

    public CustomerSubscription getByCode(String code) {
        if (!hasText(code)) {
            return null;
        }
        return customerSubscriptionMapper.selectOne(new LambdaQueryWrapper<CustomerSubscription>()
                .eq(CustomerSubscription::getCode, trimToNull(code))
                .last("limit 1"));
    }

    @Transactional
    public CustomerSubscriptionView create(CustomerSubscriptionSaveRequest request) {
        CustomerSubscription entity = new CustomerSubscription();
        apply(entity, request, true);
        entity.setCode(CodeGenerator.CUSTOMER_SUBSCRIBE_CODE.getCode());
        customerSubscriptionMapper.insert(entity);
        return getView(entity.getId());
    }

    @Transactional
    public CustomerSubscriptionView update(Long id, CustomerSubscriptionSaveRequest request) {
        CustomerSubscription entity = requireById(id);
        apply(entity, request, false);
        customerSubscriptionMapper.updateById(entity);
        return getView(entity.getId());
    }

    @Transactional
    public void delete(Long id) {
        requireById(id);
        customerSubscriptionMapper.deleteById(id);
    }

    private CustomerSubscription requireById(Long id) {
        CustomerSubscription entity = customerSubscriptionMapper.selectById(id);
        if (entity == null) {
            throw new BizException("error.plugin.customer.subscription-not-found");
        }
        return entity;
    }

    private void apply(CustomerSubscription entity, CustomerSubscriptionSaveRequest request, boolean creating) {
        String customerCode = trimToNull(request.getCustomerCode());
        if (customerCode != null && customerDomainService.getByCode(customerCode) == null) {
            throw new BizException("error.plugin.customer.linked-customer-not-found");
        }
        validateUniqueOpenid(entity.getId(), request.getProvider(), request.getPlatform(), request.getAppId(), request.getOpenid(), creating);
        entity.setCustomerCode(customerCode);
        entity.setProvider(trimToNull(request.getProvider()));
        entity.setPlatform(trimToNull(request.getPlatform()));
        entity.setSource(trimToNull(request.getSource()));
        entity.setAppId(trimToNull(request.getAppId()));
        entity.setOpenid(trimToNull(request.getOpenid()));
        entity.setUnionId(trimToNull(request.getUnionId()));
        entity.setNickname(trimToNull(request.getNickname()));
        entity.setAvatarUrl(trimToNull(request.getAvatarUrl()));
        entity.setAccountNo(trimToNull(request.getAccountNo()));
        entity.setPhoneNumber(trimToNull(request.getPhoneNumber()));
    }

    private void validateUniqueOpenid(Long currentId,
                                      String provider,
                                      String platform,
                                      String appId,
                                      String openid,
                                      boolean creating) {
        CustomerSubscription existing = customerSubscriptionMapper.selectOne(new LambdaQueryWrapper<CustomerSubscription>()
                .eq(CustomerSubscription::getProvider, trimToNull(provider))
                .eq(CustomerSubscription::getPlatform, trimToNull(platform))
                .eq(CustomerSubscription::getAppId, trimToNull(appId))
                .eq(CustomerSubscription::getOpenid, trimToNull(openid))
                .last("limit 1"));
        if (existing != null && (creating || !existing.getId().equals(currentId))) {
            throw new BizException("error.plugin.customer.subscription-exists");
        }
    }

    private List<CustomerSubscriptionView> buildViews(List<CustomerSubscription> entities) {
        List<CustomerSubscriptionView> views = new ArrayList<CustomerSubscriptionView>();
        for (CustomerSubscription entity : entities) {
            views.add(toView(entity));
        }
        return views;
    }

    private CustomerSubscriptionView toView(CustomerSubscription entity) {
        CustomerSubscriptionView view = new CustomerSubscriptionView();
        view.setId(entity.getId());
        view.setCode(entity.getCode());
        view.setCustomerCode(entity.getCustomerCode());
        Customer customer = customerDomainService.getByCode(entity.getCustomerCode());
        if (customer != null) {
            view.setCustomerName(customer.getName());
            view.setCustomerPhone(customer.getPhone());
        }
        view.setProvider(entity.getProvider());
        view.setPlatform(entity.getPlatform());
        view.setSource(entity.getSource());
        view.setAppId(entity.getAppId());
        view.setOpenid(entity.getOpenid());
        view.setUnionId(entity.getUnionId());
        view.setNickname(entity.getNickname());
        view.setAvatarUrl(entity.getAvatarUrl());
        view.setAccountNo(entity.getAccountNo());
        view.setPhoneNumber(entity.getPhoneNumber());
        view.setSilentAuthorizedAt(entity.getSilentAuthorizedAt());
        view.setPhoneAuthorizedAt(entity.getPhoneAuthorizedAt());
        view.setLastLoginTime(entity.getLastLoginTime());
        view.setCreateTime(entity.getCreateTime());
        return view;
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private String trimToNull(String value) {
        return hasText(value) ? value.trim() : null;
    }
}
