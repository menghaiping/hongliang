package com.yoao.plugin.customer.service.customer;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.utils.DateUtil;
import com.yoao.plugin.api.system.customerUser.CustomerUserInfoDTO;
import com.yoao.plugin.api.system.customerUser.CustomerUserService;
import com.yoao.plugin.customer.constant.CommonConstant;
import com.yoao.plugin.customer.dto.customer.CustomerPageRequest;
import com.yoao.plugin.customer.dto.customer.CustomerSaveOrUpdateRequest;
import com.yoao.plugin.customer.dto.mobile.CustomerInfoUpdateRequest;
import com.yoao.plugin.customer.entity.*;
import com.yoao.plugin.customer.mapper.*;
import com.yoao.plugin.customer.service.cache.CacheService;
import com.yoao.plugin.customer.vo.customer.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class CustomerDomainService implements CustomerUserService {

    private static final String DEFAULT_WECHAT_CUSTOMER_NAME = "微信客户";

    @Autowired
    private CustomerMapper customerMapper;
    @Autowired
    private CustomerInfoMapper customerInfoMapper;
    @Autowired
    private CustomerSubscriptionMapper customerSubscriptionMapper;
    @Autowired
    private CustomerAddressMapper customerAddressMapper;
    @Autowired
    private CacheService cacheService;


    public PageResult<CustomerView> pageCustomers(CustomerPageRequest request) {
        Page<Customer> page = new Page<Customer>(request.getPageNum(), request.getPageSize());
        Map<String, Object> paramMap = request.toBeanMap(CustomerView.class, "cc.create_time");
        Page<CustomerView> customerPage = customerMapper.getCustomerPage(page, paramMap);
        // 根据客户code查询客户归属
        List<CustomerView> records = customerPage.getRecords();
        return new PageResult<>(customerPage.getCurrent(), customerPage.getSize(), customerPage.getTotal(), customerPage.getRecords());
    }

    public List<CustomerExportView> exportCustomers(CustomerPageRequest request) {
        Page<Customer> page = new Page<>(request.getPageNum(), -1);
        Map<String, Object> paramMap = request.toBeanMap(CustomerView.class, "cc.create_time");
        Page<CustomerView> customerPage = customerMapper.getCustomerPage(page, paramMap);
        
        List<CustomerView> records = customerPage.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return Collections.emptyList();
        }

        return records.stream().map(view -> {
            CustomerExportView exportView = CopierCopyUtils.convertTo(view, CustomerExportView.class);
            exportView.setCreateTime(view.getCreateTime() != null ? DateUtil.formatDateTime(view.getCreateTime()) : "");
            return exportView;
        }).collect(Collectors.toList());
    }

    public CustomerView getView(Long id) {
        return buildViews(Collections.singletonList(requireById(id))).get(0);
    }

    public CustomerDetailView getDetailView(Long id) {
        CustomerDetailView view = customerMapper.getDetailById(id);
        if (view == null) {
            throw new BizException("error.plugin.customer.customer-not-found");
        }
        view.setAddress(buildAddress(view));
        return view;
    }

    public Customer getById(Long id) {
        return id == null ? null : customerMapper.selectById(id);
    }

    public Customer getByCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return null;
        }
        return customerMapper.selectOne(new LambdaQueryWrapper<Customer>()
                .eq(Customer::getCode, code.trim())
                .last("limit 1"));
    }

    public Customer getByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        return customerMapper.selectOne(new LambdaQueryWrapper<Customer>()
                .eq(Customer::getPhone, phone.trim())
                .last("limit 1"));
    }

    /**
     * 批量按客户编码查询客户列表。
     *
     * @param codes 客户编码集合
     * @return 客户列表（空集合入参返回空列表）
     */
    public List<Customer> getByCodes(Collection<String> codes) {
        if (codes == null || codes.isEmpty()) {
            return Collections.emptyList();
        }
        return customerMapper.selectList(new LambdaQueryWrapper<Customer>()
                .in(Customer::getCode, codes));
    }

    @Transactional(rollbackFor = Exception.class)
    public CustomerView create(CustomerSaveOrUpdateRequest request,
                               Long userId) {
        // 判断手机号是否已存在
        if (StringUtils.isNotBlank(request.getPhone())) {
            Customer existing = getByPhone(request.getPhone().trim());
            if (existing != null) {
                throw new BizException("error.plugin.customer.phone-bound");
            }
        }
        Customer customer = new Customer();
        customer.setCode(CodeGenerator.CUSTOMER_CODE.getShortCode());
        customer.setSourceTerminal(CommonConstant.CUSTOMER_SOURCE_TYPE_BACKEND_ENTRY);
        apply(customer, request, true);
        customer.setCreateBy(userId);
        // 初始化生命周期字段: 后台录入视为已认证线索客户
        if (customer.getStage() == null) {
            customer.setStage(CommonConstant.CUSTOMER_STAGE_CLUE);
        }
        if (customer.getAuthStatus() == null) {
            customer.setAuthStatus(CommonConstant.CUSTOMER_AUTH_AUTHORIZED);
        }
        if (CommonConstant.CUSTOMER_AUTH_AUTHORIZED.equals(customer.getAuthStatus()) && customer.getAuthTime() == null) {
            customer.setAuthTime(LocalDateTime.now());
        }
        if (customer.getBlacklistStatus() == null) {
            customer.setBlacklistStatus(CommonConstant.BLACKLIST_STATUS_NORMAL);
        }
        if (customer.getSilentStatus() == null) {
            customer.setSilentStatus(CommonConstant.SILENT_STATUS_NORMAL);
        }
        if (customer.getInvalidStatus() == null) {
            customer.setInvalidStatus(CommonConstant.INVALID_STATUS_NORMAL);
        }
        if (customer.getInPool() == null) {
            customer.setInPool(CommonConstant.POOL_STATUS_NO);
        }
        if (customer.getReturnPoolCount() == null) {
            customer.setReturnPoolCount(0);
        }
        CustomerInfo customerInfo = applyCustomerInfo(request, customer.getCode());
        customerMapper.insert(customer);
        if (Objects.nonNull(customerInfo)) {
            customerInfo.setCreateBy(userId);
            customerInfoMapper.insert(customerInfo);
        }
        return getView(customer.getId());
    }

    @Transactional
    public Customer createByPhone(String phone, String defaultName) {
        Customer customer = getByPhone(phone);
        if (customer != null) {
            return customer;
        }
        Customer entity = new Customer();
        entity.setName(trimToNull(defaultName) == null ? maskPhone(phone) : trimToNull(defaultName));
        entity.setPhone(normalizePhone(phone));
        entity.setCode(CodeGenerator.CUSTOMER_CODE.getShortCode());
        entity.setSourceTerminal(CommonConstant.CUSTOMER_SOURCE_TYPE_MINI_PROGRAM);
        // 初始化生命周期字段: 有手机号视为已认证线索客户
        entity.setStage(CommonConstant.CUSTOMER_STAGE_CLUE);
        entity.setAuthStatus(CommonConstant.CUSTOMER_AUTH_AUTHORIZED);
        entity.setAuthTime(LocalDateTime.now());
        entity.setBlacklistStatus(CommonConstant.BLACKLIST_STATUS_NORMAL);
        entity.setSilentStatus(CommonConstant.SILENT_STATUS_NORMAL);
        entity.setInvalidStatus(CommonConstant.INVALID_STATUS_NORMAL);
        entity.setInPool(CommonConstant.POOL_STATUS_NO);
        entity.setReturnPoolCount(0);
        customerMapper.insert(entity);
        return entity;
    }

    @Transactional
    public Customer createWechatCustomer(String defaultName) {
        Customer entity = new Customer();
        entity.setName(trimToNull(defaultName) == null ? DEFAULT_WECHAT_CUSTOMER_NAME : trimToNull(defaultName));
        entity.setCode(CodeGenerator.CUSTOMER_CODE.getShortCode());
        entity.setSourceTerminal(CommonConstant.CUSTOMER_SOURCE_TYPE_MINI_PROGRAM);
        // 初始化生命周期字段: 静默登录创建的是粉丝(未认证)
        entity.setStage(CommonConstant.CUSTOMER_STAGE_FANS);
        entity.setAuthStatus(CommonConstant.CUSTOMER_AUTH_UNAUTHORIZED);
        entity.setBlacklistStatus(CommonConstant.BLACKLIST_STATUS_NORMAL);
        entity.setSilentStatus(CommonConstant.SILENT_STATUS_NORMAL);
        entity.setInvalidStatus(CommonConstant.INVALID_STATUS_NORMAL);
        entity.setInPool(CommonConstant.POOL_STATUS_NO);
        entity.setReturnPoolCount(0);
        customerMapper.insert(entity);

//        customerBelongDomainService.applyCustomerBelong(entity.getCode(), entity.getId());
        return entity;
    }

    @Transactional
    public CustomerView update(Long id, CustomerSaveOrUpdateRequest request,
                               Long userId) {
        Customer customer = requireById(id);
        apply(customer, request, false);
        customerMapper.updateById(customer);
        CustomerInfo customerInfo = applyCustomerInfo(request, customer.getCode());
        if (Objects.nonNull(customerInfo)) {
            if (Objects.nonNull(customerInfo.getId())) {
                customerInfo.setUpdateBy(userId);
                customerInfo.setUpdateTime(LocalDateTime.now());
                customerInfoMapper.updateById(customerInfo);
            } else {
                customerInfo.setCreateBy(userId);
                customerInfoMapper.insert(customerInfo);
            }
        }

        // 编辑时如果前端传入了校区编码，同步更新归属记录和主表校区字段
        if (StringUtils.isNotBlank(request.getOrgCode())) {
            customer.setBelongCampus(request.getOrgCode());
            customerMapper.updateById(customer);
        }
        return getView(customer.getId());
    }

    @Transactional
    public Customer bindPhone(Long id, String phone) {
        Customer customer = requireById(id);
        return bindPhone(customer.getCode(), phone);
    }

    @Transactional
    public Customer bindPhone(String customerCode, String phone) {
        Customer customer = requireByCode(customerCode);
        String normalizedPhone = normalizePhone(phone);
        Customer existing = getByPhone(normalizedPhone);
        if (existing != null && !existing.getCode().equals(customer.getCode())) {
            throw new BizException("error.plugin.customer.phone-bound");
        }
        customer.setUpdateTime(LocalDateTime.now());
        customer.setPhone(normalizedPhone);
        customerMapper.updateById(customer);
        return customer;
    }

    @Transactional
    public Customer updateWechatProfile(Long id, String nickname, String avatarUrl) {
        Customer customer = requireById(id);
        return updateWechatProfile(customer.getCode(), nickname, avatarUrl);
    }

    @Transactional
    public Customer updateWechatProfile(String customerCode, String nickname, String avatarUrl) {
        Customer customer = requireByCode(customerCode);
        boolean changed = false;
        if ((customer.getName() == null || customer.getName().trim().isEmpty() || DEFAULT_WECHAT_CUSTOMER_NAME.equals(customer.getName()))
                && nickname != null && !nickname.trim().isEmpty()) {
            customer.setName(nickname.trim());
            changed = true;
        }
        if (changed) {
            customerMapper.updateById(customer);
        }
        return customer;
    }

    /**
     * 设置推荐人编码（仅当客户尚无推荐人时才设置，避免覆盖已有推荐人）
     *
     * @param customerCode        客户编码
     * @param refereeCustomerCode 推荐人客户编码
     */
    @Transactional
    public void setRefereeIfAbsent(String customerCode, String refereeCustomerCode) {
        if (StringUtils.isBlank(customerCode) || StringUtils.isBlank(refereeCustomerCode)) {
            return;
        }
        Customer customer = getByCode(customerCode);
        if (customer == null) {
            return;
        }
        if (StringUtils.isNotBlank(customer.getRefereeCustomerCode())) {
            return; // 已有推荐人，不覆盖
        }
        customer.setRefereeCustomerCode(refereeCustomerCode.trim());
        customerMapper.updateById(customer);
    }

    /**
     * 设置认证时分享人编码（客户通过分享人进入小程序并完成手机号认证时记录）
     * 仅当分享人编码非空时设置，自己直接进入小程序认证时不设置
     *
     * @param customerCode      客户编码
     * @param sharerCustomerCode 认证时分享人客户编码
     */
    @Transactional
    public void setAuthRefereeCode(String customerCode, String sharerCustomerCode) {
        if (StringUtils.isBlank(customerCode) || StringUtils.isBlank(sharerCustomerCode)) {
            return;
        }
        Customer customer = getByCode(customerCode);
        if (customer == null) {
            return;
        }
        customer.setAuthRefereeCustomerCode(sharerCustomerCode.trim());
        customerMapper.updateById(customer);
    }

    /**
     * 保存客户拉新来源信息（仅首次设置，不覆盖已有值）。
     * 小程序客户进系统时前端传入来源大类/中类/小类，用于记录客户拉新方式。
     *
     * @param customerCode           客户编码
     * @param registerSourceCategory 来源大类（流量入口）：poster、link、moment
     * @param registerSourceType     来源中类（内容形态）：product、card、courseware、audio
     * @param registerSourceDetail   来源小类（具体ID）：课程code、课件code等
     */
    @Transactional
    public void saveRegisterSourceIfAbsent(String customerCode,
                                            String registerSourceCategory,
                                            String registerSourceType,
                                            String registerSourceDetail) {
        if (StringUtils.isBlank(customerCode)) {
            return;
        }
        Customer customer = getByCode(customerCode);
        if (customer == null) {
            return;
        }
        // 已有来源信息则不覆盖
        if (StringUtils.isNotBlank(customer.getRegisterSourceType())) {
            return;
        }
        boolean changed = false;
        if (StringUtils.isNotBlank(registerSourceCategory)) {
            customer.setRegisterSourceCategory(registerSourceCategory.trim());
            changed = true;
        }
        if (StringUtils.isNotBlank(registerSourceType)) {
            customer.setRegisterSourceType(registerSourceType.trim());
            changed = true;
        }
        if (StringUtils.isNotBlank(registerSourceDetail)) {
            customer.setRegisterSourceDetail(registerSourceDetail.trim());
            changed = true;
        }
        if (changed) {
            customerMapper.updateById(customer);
        }
    }

    /**
     * 逻辑删除客户及其关联数据（归属、扩展信息、地址）。
     * 仅用于小程序流程中临时客户的清理（如静默登录创建的临时客户被手机号认证合并到已有客户时）。
     *
     * @param customerCode 客户编码
     */
    @Transactional
    public void deleteByCode(String customerCode) {
        if (StringUtils.isBlank(customerCode)) {
            return;
        }
        Customer customer = getByCode(customerCode);
        if (customer == null) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        customerMapper.update(new LambdaUpdateWrapper<Customer>()
                .eq(Customer::getCode, customerCode)
                .set(Customer::getDeleted, 1)
                .set(Customer::getUpdateTime, now));
        customerInfoMapper.update(new LambdaUpdateWrapper<CustomerInfo>()
                .eq(CustomerInfo::getCustomerCode, customerCode)
                .set(CustomerInfo::getDeleted, 1)
                .set(CustomerInfo::getUpdateTime, now));
        customerAddressMapper.update(new LambdaUpdateWrapper<CustomerAddress>()
                .eq(CustomerAddress::getCustomerCode, customerCode)
                .set(CustomerAddress::getDeleted, 1)
                .set(CustomerAddress::getUpdateTime, now));
    }

    @Transactional
    public Boolean delete(List<Long> ids, Long userId) {
        List<Customer> customers = customerMapper.selectBatchIds(ids);
        if (CollectionUtils.isEmpty(customers)) {
            throw new BizException("error.plugin.customer.customer-not-found");
        }
        List<String> customerCodeList = customers.stream().map(Customer::getCode).collect(Collectors.toList());
        customerMapper.update(new LambdaUpdateWrapper<Customer>().in(Customer::getCode, customerCodeList)
                .set(Customer::getDeleted, 1)
                .set(Customer::getUpdateTime, LocalDateTime.now())
                .set(Customer::getUpdateBy, userId));
        customerInfoMapper.update(new LambdaUpdateWrapper<CustomerInfo>().in(CustomerInfo::getCustomerCode, customerCodeList)
                .set(CustomerInfo::getDeleted, 1)
                .set(CustomerInfo::getUpdateTime, LocalDateTime.now())
                .set(CustomerInfo::getUpdateBy, userId));
        customerSubscriptionMapper.update(new LambdaUpdateWrapper<CustomerSubscription>().in(CustomerSubscription::getCustomerCode, customerCodeList)
                .set(CustomerSubscription::getDeleted, 1)
                .set(CustomerSubscription::getUpdateTime, LocalDateTime.now())
                .set(CustomerSubscription::getUpdateBy, userId));
        customerAddressMapper.update(new LambdaUpdateWrapper<CustomerAddress>().in(CustomerAddress::getCustomerCode, customerCodeList)
                .set(CustomerAddress::getDeleted, 1)
                .set(CustomerAddress::getUpdateTime, LocalDateTime.now())
                .set(CustomerAddress::getUpdateBy, userId));
        return Boolean.TRUE;
    }

    private String buildAddress(CustomerDetailView view) {
        StringBuilder sb = new StringBuilder();
        appendAddressPart(sb, view.getCountry());
        appendAddressPart(sb, view.getProvince());
        appendAddressPart(sb, view.getCity());
        appendAddressPart(sb, view.getDistrict());
        appendAddressPart(sb, view.getDetailAddress());
        return sb.length() > 0 ? sb.toString() : null;
    }

    private void appendAddressPart(StringBuilder sb, String part) {
        if (part != null && !part.trim().isEmpty()) {
            sb.append(part.trim());
        }
    }


    private Customer requireById(Long id) {
        Customer customer = customerMapper.selectById(id);
        if (customer == null) {
            throw new BizException("error.plugin.customer.customer-not-found");
        }
        return customer;
    }

    private Customer requireByCode(String code) {
        Customer customer = getByCode(code);
        if (customer == null) {
            throw new BizException("error.plugin.customer.customer-not-found");
        }
        return customer;
    }

    private void apply(Customer customer, CustomerSaveOrUpdateRequest request, boolean creating) {
        String normalizedPhone = normalizeNullablePhone(request.getPhone());
        if (normalizedPhone != null) {
            Customer existing = getByPhone(normalizedPhone);
            if (existing != null && (creating || !existing.getId().equals(customer.getId()))) {
                throw new BizException("error.plugin.customer.phone-bound");
            }
        }
        customer.setName(trimToNull(request.getName()));
        customer.setPhone(normalizedPhone);
        customer.setGender(trimToNull(request.getGender()));
        customer.setBirthday(request.getBirthday());
        customer.setContactMobile(trimToNull(request.getContactMobile()));
        customer.setContactName(trimToNull(request.getContactName()));
        customer.setRefereeCustomerCode(trimToNull(request.getRefereeCustomerCode()));
        customer.setHeadImg(trimToNull(request.getHeadImg()));
        customer.setSourceType(trimToNull(request.getSourceType()));
        customer.setNickname(trimToNull(request.getNickname()));
        customer.setWechat(trimToNull(request.getWechat()));
        customer.setQq(trimToNull(request.getQq()));
        customer.setEmail(trimToNull(request.getEmail()));
        customer.setIdNumber(trimToNull(request.getIdNumber()));
        customer.setRemarks(trimToNull(request.getRemarks()));
        customer.setBelongCampus(trimToNull(request.getOrgCode()));
    }

    private CustomerInfo applyCustomerInfo(CustomerSaveOrUpdateRequest request,
                                           String customerCode
    ) {
        LambdaQueryWrapper<CustomerInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerInfo::getCustomerCode, customerCode);
        CustomerInfo customerInfo = customerInfoMapper.selectOne(wrapper);
        if (Objects.isNull(customerInfo)) {
            customerInfo = new CustomerInfo();
        }
        customerInfo.setCode(CodeGenerator.CUSTOMER_INFO_CODE.getCode());
        customerInfo.setCountry(trimToNull(request.getCountry()));
        customerInfo.setProvince(trimToNull(request.getProvince()));
        customerInfo.setCity(trimToNull(request.getCity()));
        customerInfo.setDistrict(trimToNull(request.getDistrict()));
        customerInfo.setDetailAddress(trimToNull(request.getDetailAddress()));
        if (Objects.nonNull(customerInfo.getId())) {
            return customerInfo;
        }
        if (StringUtils.isBlank(customerInfo.getCountry()) &&
                StringUtils.isBlank(customerInfo.getProvince()) &&
                StringUtils.isBlank(customerInfo.getCity()) &&
                StringUtils.isBlank(customerInfo.getDistrict()) &&
                StringUtils.isBlank(customerInfo.getDetailAddress())) {
            return null;
        }
        customerInfo.setCustomerCode(customerCode);
        return customerInfo;
    }



    private String trimToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    private String normalizeNullablePhone(String phone) {
        String value = trimToNull(phone);
        return value == null ? null : normalizePhone(value);
    }

    private String normalizePhone(String phone) {
        String value = phone == null ? null : phone.trim();
        if (value == null || value.isEmpty()) {
            throw new BizException("error.plugin.customer.phone-required");
        }
        return value;
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return DEFAULT_WECHAT_CUSTOMER_NAME;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    private List<CustomerView> buildViews(List<Customer> customers) {
        List<CustomerView> views = new ArrayList<CustomerView>();
        for (Customer customer : customers) {
            views.add(toView(customer));
        }
        return views;
    }

    private CustomerView toView(Customer customer) {
        CustomerView view = new CustomerView();
        view.setId(customer.getId());
        view.setName(customer.getName());
        view.setPhone(customer.getPhone());
        view.setCreateTime(customer.getCreateTime());
        view.setSourceType(customer.getSourceType());
        view.setCode(customer.getCode());
        view.setCampusCode(customer.getBelongCampus());
        if (StringUtils.isNotBlank(customer.getBelongCampus())) {
            view.setCampusName(cacheService.getOrgNameByCode(customer.getBelongCampus()));
        }
        return view;
    }



    public UaCustomerInfoView getCustomerInfo(String customerCode) {
        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Customer::getCode, customerCode);
        Customer customer = customerMapper.selectOne(wrapper);
        if (Objects.isNull(customer)) {
            return null;
        }
        UaCustomerInfoView view = new UaCustomerInfoView();
        BeanUtils.copyProperties(customer, view);
        view.setCustomerId(customer.getId());
        view.setCustomerCode(customer.getCode());
        view.setBelongCampus(customer.getBelongCampus());
        // 填充校区编码和名称，与后台 CRM 保持一致
        view.setCampusCode(customer.getBelongCampus());
        if (StringUtils.isNotBlank(customer.getBelongCampus())) {
            view.setCampusName(cacheService.getOrgNameByCode(customer.getBelongCampus()));
        }
        CustomerSubscription customerSubscription = customerSubscriptionMapper.selectOne(new LambdaQueryWrapper<CustomerSubscription>()
                .eq(CustomerSubscription::getCustomerCode, customerCode).orderByDesc(CustomerSubscription::getId)
                .last("limit 1"));
        if (Objects.nonNull(customerSubscription)) {
            BeanUtils.copyProperties(customerSubscription, view);
            view.setCustomerSubscribeId(customerSubscription.getId());
            view.setCustomerSubscribeCode(customerSubscription.getCode());
            view.setWechatNo(customerSubscription.getAccountNo());
            view.setPhoneAuthorized(org.springframework.util.StringUtils.hasText(customer.getPhone()));
        }
        if (StringUtils.isNotBlank(customer.getHeadImg())) {
            view.setAvatarUrl(customer.getHeadImg());
        }
        CustomerInfo customerInfo = customerInfoMapper.selectOne(new LambdaQueryWrapper<CustomerInfo>()
                .eq(CustomerInfo::getCustomerCode, customerCode));
        if (Objects.nonNull(customerInfo)) {
            BeanUtils.copyProperties(customerInfo, view);
        }
        view.setCountryName(cacheService.getDictValueByCode(view.getCountry()));
        // province/city/district 存储的是行政区划代码，getDictValueByCode 按 dict code 查找无法匹配
        // 省市区名称由移动端前端根据字典树自行转换
        view.setGenderName(cacheService.getDictValueByCode(view.getGender()));
        // 归属状态：优先查找永久锁定记录，避免重复归属记录导致锁定状态判断错误
        return view;
    }

    @Transactional(rollbackFor = Exception.class)
    public Boolean updateCustomerInfo(String customerCode, CustomerInfoUpdateRequest request,
                                      Long userId) {
        requireByCode(customerCode);

        // 更新客户基本信息：仅更新传入的非空字段
        LambdaUpdateWrapper<Customer> customerWrapper = new LambdaUpdateWrapper<>();
        customerWrapper.eq(Customer::getCode, customerCode);
        boolean hasCustomerUpdate = false;
        if (StringUtils.isNotBlank(request.getName())) {
            customerWrapper.set(Customer::getName, request.getName().trim());
            hasCustomerUpdate = true;
        }
        if (StringUtils.isNotBlank(request.getGender())) {
            customerWrapper.set(Customer::getGender, request.getGender().trim());
            hasCustomerUpdate = true;
        }
        if (request.getBirthday() != null) {
            customerWrapper.set(Customer::getBirthday, request.getBirthday());
            hasCustomerUpdate = true;
        }
        if (StringUtils.isNotBlank(request.getHeadImg())) {
            customerWrapper.set(Customer::getHeadImg, request.getHeadImg().trim());
            hasCustomerUpdate = true;
        }
        if (hasCustomerUpdate) {
            customerWrapper.set(Customer::getUpdateBy, userId);
            customerMapper.update(null, customerWrapper);
        }

        // 更新客户地址信息：仅更新传入的非空字段
        boolean hasAddressUpdate = StringUtils.isNotBlank(request.getCountry())
                || StringUtils.isNotBlank(request.getProvince())
                || StringUtils.isNotBlank(request.getCity())
                || StringUtils.isNotBlank(request.getDistrict())
                || StringUtils.isNotBlank(request.getDetailAddress());
        if (!hasAddressUpdate) {
            return Boolean.TRUE;
        }

        CustomerInfo customerInfo = customerInfoMapper.selectOne(new LambdaQueryWrapper<CustomerInfo>()
                .eq(CustomerInfo::getCustomerCode, customerCode));
        if (Objects.isNull(customerInfo)) {
            CustomerInfo newInfo = new CustomerInfo();
            newInfo.setCode(CodeGenerator.CUSTOMER_INFO_CODE.getCode());
            newInfo.setCustomerCode(customerCode);
            newInfo.setCountry(trimToNull(request.getCountry()));
            newInfo.setProvince(trimToNull(request.getProvince()));
            newInfo.setCity(trimToNull(request.getCity()));
            newInfo.setDistrict(trimToNull(request.getDistrict()));
            newInfo.setDetailAddress(trimToNull(request.getDetailAddress()));
            newInfo.setCreateBy(userId);
            customerInfoMapper.insert(newInfo);
            return Boolean.TRUE;
        }

        LambdaUpdateWrapper<CustomerInfo> infoWrapper = new LambdaUpdateWrapper<>();
        infoWrapper.eq(CustomerInfo::getCustomerCode, customerCode);
        if (StringUtils.isNotBlank(request.getCountry())) {
            infoWrapper.set(CustomerInfo::getCountry, request.getCountry().trim());
        }
        if (StringUtils.isNotBlank(request.getProvince())) {
            infoWrapper.set(CustomerInfo::getProvince, request.getProvince().trim());
        }
        if (StringUtils.isNotBlank(request.getCity())) {
            infoWrapper.set(CustomerInfo::getCity, request.getCity().trim());
        }
        if (StringUtils.isNotBlank(request.getDistrict())) {
            infoWrapper.set(CustomerInfo::getDistrict, request.getDistrict().trim());
        }
        if (StringUtils.isNotBlank(request.getDetailAddress())) {
            infoWrapper.set(CustomerInfo::getDetailAddress, request.getDetailAddress().trim());
        }
        infoWrapper.set(CustomerInfo::getUpdateBy, userId);
        infoWrapper.set(CustomerInfo::getUpdateTime, LocalDateTime.now());
        customerInfoMapper.update(infoWrapper);
        return Boolean.TRUE;
    }


    @Override
    public List<CustomerUserInfoDTO> getCustomerUserInfoByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        List<Customer> customers = customerMapper.selectList(
                new LambdaQueryWrapper<Customer>()
                        .in(Customer::getId, ids)
        );
        if (customers == null || customers.isEmpty()) {
            return Collections.emptyList();
        }
        return customers.stream().map(customer -> {
            CustomerUserInfoDTO dto = new CustomerUserInfoDTO();
            dto.setId(customer.getId());
            dto.setCode(customer.getCode());
            dto.setName(customer.getName());
            dto.setPhone(customer.getPhone());
            return dto;
        }).collect(Collectors.toList());
    }
}
