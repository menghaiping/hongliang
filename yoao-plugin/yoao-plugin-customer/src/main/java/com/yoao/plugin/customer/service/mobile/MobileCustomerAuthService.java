package com.yoao.plugin.customer.service.mobile;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yoao.boot.auth.CurrentLoginUser;
import com.yoao.boot.auth.CurrentUserUtils;
import com.yoao.boot.auth.TokenSession;
import com.yoao.boot.auth.TokenSessionService;
import com.yoao.boot.cache.RedisCacheService;
import com.yoao.boot.cache.RuntimeConfigStore;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.message.model.MessageChannel;
import com.yoao.boot.message.model.MessageChannelRequest;
import com.yoao.boot.message.model.MessageSendRequest;
import com.yoao.boot.message.service.MessageClient;
import com.yoao.plugin.customer.config.MobileRuntimeProperties;
import com.yoao.plugin.customer.config.WechatMiniProgramProperties;
import com.yoao.plugin.customer.dto.mobile.MobileSmsCodeLoginRequest;
import com.yoao.plugin.customer.dto.mobile.MobileSmsCodeSendRequest;
import com.yoao.plugin.customer.dto.mobile.WechatPhoneAuthorizeRequest;
import com.yoao.plugin.customer.dto.mobile.WechatSilentLoginRequest;
import com.yoao.plugin.customer.entity.Customer;
import com.yoao.plugin.customer.entity.CustomerSubscription;
import com.yoao.plugin.customer.mapper.CustomerSubscriptionMapper;
import com.yoao.plugin.customer.service.customer.CustomerDomainService;
import com.yoao.plugin.customer.vo.mobile.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import jakarta.servlet.http.HttpServletResponse;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
public class MobileCustomerAuthService {

    private static final String WECHAT_PROVIDER = "wechat";
    private static final String WECHAT_MINI_PLATFORM = "wechat_mini_program";
    private static final String SMS_CODE_CACHE_MODULE = "mobile-customer-auth-sms-code";
    private static final String WECHAT_SESSION_KEY_CACHE_MODULE = "mobile-customer-wechat-session-key";
    private static final String SMS_CODE_TEMPLATE_KEY = "verify-code";
    private static final String SMS_CODE_PARAM_NAME = "number";
    private static final String DEFAULT_REFRESH_SOURCE = "app";
    private static final Duration WECHAT_SESSION_KEY_TTL = Duration.ofHours(2);
    private static final SecureRandom RANDOM = new SecureRandom();

    @Autowired
    private RedisCacheService redisCacheService;

    @Autowired
    private MessageClient messageClient;

    @Autowired
    private MobileRuntimeProperties mobileRuntimeProperties;

    @Autowired
    private MobileTokenService mobileTokenService;

    @Autowired
    private CustomerDomainService customerDomainService;

    @Autowired
    private CustomerSubscriptionMapper customerSubscriptionMapper;

    @Autowired
    private WechatMiniProgramService wechatMiniProgramService;

    @Autowired
    private WechatMiniProgramProperties wechatMiniProgramProperties;

    @Autowired
    private TokenSessionService tokenSessionService;

    @Autowired
    private RuntimeConfigStore runtimeConfigStore;

    @Autowired
    private Environment env;


    @Transactional
    public MobileSmsCodeSendView sendSmsCode(MobileSmsCodeSendRequest request) {
        String phone = normalizePhone(request.getPhone());
        String code = randomCode(mobileRuntimeProperties.getSmsCodeLength());
        messageClient.send(buildSmsCodeRequest(phone, code));
        redisCacheService.put(SMS_CODE_CACHE_MODULE, phone, code, Duration.ofMinutes(mobileRuntimeProperties.getSmsCodeTtlMinutes()));
        ensureCustomerByPhone(phone, null);
        return new MobileSmsCodeSendView(phone, mobileRuntimeProperties.getSmsCodeTtlMinutes());
    }

    @Transactional
    public MobileLoginResponse loginBySmsCode(MobileSmsCodeLoginRequest request) {
        String phone = normalizePhone(request.getPhone());
        verifySmsCode(phone, request.getCode());
        Customer customer = ensureCustomerByPhone(phone, null);
        return mobileTokenService.issueCustomerToken(
            customer.getId(),
            buildCustomerAccount(customer.getCode(), phone),
            "mobile_sms_code",
            buildProfile(customer, null, resolveSource(request.getSource(), DEFAULT_REFRESH_SOURCE))
        );
    }

    @Transactional
    public MobileLoginResponse loginByWechatSilent(WechatSilentLoginRequest request) {
        log.info("静默授权参数：{}", JSON.toJSONString(request));
        WechatSessionView session = wechatMiniProgramService.code2Session(request.getCode());
        cacheWechatSessionKey(session);
        String source = resolveSource(request.getSource(), wechatMiniProgramProperties.getDefaultSource());
        CustomerSubscription subscription = getOrCreateSubscription(session.getOpenid(), session.getUnionId(), source);
        Customer customer = resolveCustomerForSilent(subscription, request.getNickname(), request.getAvatarUrl());
        updateSubscriptionProfile(subscription, customer.getCode(), request.getNickname(), request.getAvatarUrl(), request.getWechatNo(), null, true, false);
        // 记录分享链路（来自分享链接时）
        String sharerCode = resolveSharerCode(request.getShareCustomerUserId());
        // 保存拉新来源信息（小程序前端传入的来源大类/中类/小类）
        try {
            customerDomainService.saveRegisterSourceIfAbsent(
                customer.getCode(),
                request.getRegisterSourceCategory(),
                request.getRegisterSourceType(),
                request.getRegisterSourceDetail()
            );
        } catch (Exception ignored) {
            // 保存拉新来源失败不影响主流程
        }

        CustomerSubscription updatedSubscription = customerSubscriptionMapper.selectById(subscription.getId());
        return mobileTokenService.issueCustomerToken(
            customer.getId(),
            buildWechatAccount(customer.getCode(), session.getOpenid()),
            "wechat_mini_silent",
            buildProfile(customer, updatedSubscription, source)
        );
    }

    @Transactional
    public MobileLoginResponse authorizeWechatPhone(WechatPhoneAuthorizeRequest request) {
        String openId = requireText(request.getOpenId(), "error.plugin.customer.wechat-openid-failed");
        String sessionKey = redisCacheService.get(WECHAT_SESSION_KEY_CACHE_MODULE, openId, String.class);
        WechatPhoneInfoView phoneInfo = wechatMiniProgramService.decryptPhoneNumber(sessionKey, request.getEncryptedData(), request.getIv());
        String phone = normalizePhone(firstNonBlank(phoneInfo.getPhoneNumber(), phoneInfo.getPurePhoneNumber()));
        String source = resolveSource(request.getSource(), wechatMiniProgramProperties.getDefaultSource());
        CustomerSubscription subscription = getOrCreateSubscription(openId, null, source);
        Customer customer = resolveCustomerForPhoneAuthorization(subscription, phone, request.getNickname(), request.getAvatarUrl());
        customerDomainService.bindPhone(customer.getCode(), phone);
        customerDomainService.updateWechatProfile(customer.getCode(), request.getNickname(), request.getAvatarUrl());
        updateSubscriptionProfile(subscription, customer.getCode(), request.getNickname(), request.getAvatarUrl(), request.getWechatNo(), phone, true, true);

        // 记录分享链路
        String sharerCode = resolveSharerCode(request.getShareCustomerUserId());
        // 记录认证时分享人编码（通过分享人进入小程序并完成手机号认证时保存）
        try {
            customerDomainService.setAuthRefereeCode(customer.getCode(), sharerCode);
        } catch (Exception ignored) {
            // 保存认证分享人失败不影响主流程
        }
        // 保存拉新来源信息（小程序前端传入的来源大类/中类/小类）
        try {
            customerDomainService.saveRegisterSourceIfAbsent(
                customer.getCode(),
                request.getRegisterSourceCategory(),
                request.getRegisterSourceType(),
                request.getRegisterSourceDetail()
            );
        } catch (Exception ignored) {
            // 保存拉新来源失败不影响主流程
        }
        Customer updatedCustomer = customerDomainService.getByCode(customer.getCode());
        CustomerSubscription updatedSubscription = customerSubscriptionMapper.selectById(subscription.getId());
        if(StringUtils.hasText(request.getShareCustomerUserId())) {
            CustomerSubscription sharSubscribe = customerSubscriptionMapper.selectById(Long.parseLong(request.getShareCustomerUserId()));
        }
        return mobileTokenService.issueCustomerToken(
            updatedCustomer.getId(),
            buildWechatAccount(updatedCustomer.getCode(), openId),
            "wechat_mini_phone",
            buildProfile(updatedCustomer, updatedSubscription, source)
        );
    }

    @Transactional(readOnly = true)
    public MobileLoginResponse refresh(String refreshToken) {
        TokenSession session = tokenSessionService.getRefreshSession(requireText(refreshToken, "刷新令牌不能为空"));
        if (session == null || session.getPrincipalId() == null) {
            throw new BizException("刷新令牌无效或已过期");
        }
        Customer customer = customerDomainService.getById(session.getPrincipalId());
        if (customer == null) {
            throw new BizException("error.plugin.customer.customer-not-found");
        }
        CustomerSubscription subscription = findLatestSubscription(customer.getCode());
        String source = resolveRefreshSource(subscription);
        String account = resolveRefreshAccount(customer, subscription, session.getAccount());
        String loginType = requireText(session.getLoginType(), "登录类型不能为空");
        return mobileTokenService.issueCustomerToken(
            customer.getId(),
            account,
            loginType,
            buildProfile(customer, subscription, source),
            session.getAccessTtlMinutes()
        );
    }

    /**
     * 清除移动端客户登录令牌。
     *
     * <p>移动端登录令牌以 access/refresh 成对保存，清除其中任一令牌时同时
     * 失效当前会话的两个令牌，避免 refresh token 继续换取新的 access token。</p>
     *
     * @param token 需要清除的 access token 或 refresh token
     */
    public void clearToken(String token) {
        if (!StringUtils.hasText(token)) {
            return;
        }
        String normalizedToken = token.trim();
        TokenSession session = tokenSessionService.getAccessSession(normalizedToken);
        if (session == null) {
            session = tokenSessionService.getRefreshSession(normalizedToken);
        }
        if (session != null) {
            tokenSessionService.evictUserSession(session);
            return;
        }
        // 会话可能已过期或已被清理，仍尝试删除传入 token 对应的缓存键。
        tokenSessionService.evict(normalizedToken);
    }

    @Transactional(readOnly = true)
    public MobileCustomerProfileView currentCustomerProfile() {
        CurrentLoginUser currentUser = CurrentUserUtils.currentMobileUser();
        if (currentUser == null || currentUser.getUserId() == null) {
            throw new BizException(HttpServletResponse.SC_UNAUTHORIZED, "请先登录");
        }
        Customer customer = customerDomainService.getById(currentUser.getUserId());
        if (customer == null) {
            throw new BizException("error.plugin.customer.customer-not-found");
        }
        CustomerSubscription subscription = findLatestSubscription(customer.getCode());
        return buildProfile(customer, subscription, resolveRefreshSource(subscription));
    }

    private Customer ensureCustomerByPhone(String phone, String defaultName) {
        Customer customer = customerDomainService.getByPhone(phone);
        if (customer != null) {
            return customer;
        }
        return customerDomainService.createByPhone(phone, defaultName);
    }

    private void cacheWechatSessionKey(WechatSessionView session) {
        if (session != null && StringUtils.hasText(session.getOpenid()) && StringUtils.hasText(session.getSessionKey())) {
            redisCacheService.put(WECHAT_SESSION_KEY_CACHE_MODULE, session.getOpenid().trim(), session.getSessionKey().trim(), WECHAT_SESSION_KEY_TTL);
        }
    }

    private Customer resolveCustomerForSilent(CustomerSubscription subscription, String nickname, String avatarUrl) {
        if (StringUtils.hasText(subscription.getCustomerCode())) {
            Customer existing = customerDomainService.getByCode(subscription.getCustomerCode());
            if (existing != null) {
                customerDomainService.updateWechatProfile(existing.getCode(), nickname, avatarUrl);
                return existing;
            }
        }
        String defaultName = StringUtils.hasText(nickname) ? nickname.trim() : "wechat_customer";
        return customerDomainService.createWechatCustomer(defaultName);
    }

    private Customer resolveCustomerForPhoneAuthorization(CustomerSubscription subscription,
                                                          String phone,
                                                          String nickname,
                                                          String avatarUrl) {
        if (StringUtils.hasText(subscription.getCustomerCode())) {
            Customer existing = customerDomainService.getByCode(subscription.getCustomerCode());
            if (existing != null) {
                Customer phoneOwner = customerDomainService.getByPhone(phone);
                if (phoneOwner != null && !phoneOwner.getCode().equals(existing.getCode())) {
                    // 手机号属于另一个已有客户（如后台创建的客户），将订阅和关联数据合并到手机号所有者，清理临时客户
                    log.info("手机号授权发现重复客户，合并临时客户[{}]到手机号所有者[{}]", existing.getCode(), phoneOwner.getCode());
                    mergeTempCustomerIntoPhoneOwner(subscription, existing, phoneOwner);
                    customerDomainService.updateWechatProfile(phoneOwner.getCode(), nickname, avatarUrl);
                    return phoneOwner;
                }
                // 手机号无其他归属客户，直接将手机号绑定到订阅关联的客户
                return existing;
            }
        }
        Customer phoneOwner = customerDomainService.getByPhone(phone);
        if (phoneOwner != null) {
            customerDomainService.updateWechatProfile(phoneOwner.getCode(), nickname, avatarUrl);
            return phoneOwner;
        }
        return customerDomainService.createByPhone(phone, nickname);
    }

    /**
     * 将临时客户（静默登录创建）的订阅转移到目标客户，并逻辑删除临时客户。
     *
     * <p>场景：后台已创建客户A（手机号X），用户又在小程序静默登录产生了临时客户B，
     * 手机号授权时发现手机号属于客户A，此时需将B的订阅转给A，并清理B。</p>
     *
     * @param subscription 当前订阅记录
     * @param tempCustomer 静默登录创建的临时客户（将被清理）
     * @param phoneOwner   手机号所属的客户（保留）
     */
    private void mergeTempCustomerIntoPhoneOwner(CustomerSubscription subscription,
                                                  Customer tempCustomer,
                                                  Customer phoneOwner) {
        // 1. 将当前订阅记录转移到手机号所有者
        subscription.setCustomerCode(phoneOwner.getCode());
        subscription.setUpdateTime(LocalDateTime.now());
        customerSubscriptionMapper.updateById(subscription);

        // 2. 转移临时客户名下的其他订阅记录（如有）
        List<CustomerSubscription> otherSubscriptions = customerSubscriptionMapper.selectList(
            new LambdaQueryWrapper<CustomerSubscription>()
                .eq(CustomerSubscription::getCustomerCode, tempCustomer.getCode()));
        for (CustomerSubscription sub : otherSubscriptions) {
            sub.setCustomerCode(phoneOwner.getCode());
            sub.setUpdateTime(LocalDateTime.now());
            customerSubscriptionMapper.updateById(sub);
        }

        // 3. 逻辑删除临时客户及其关联数据
        customerDomainService.deleteByCode(tempCustomer.getCode());
    }

    private CustomerSubscription getOrCreateSubscription(String openid, String unionId, String source) {
        if (!StringUtils.hasText(openid)) {
            throw new BizException("error.plugin.customer.wechat-openid-failed");
        }
        CustomerSubscription subscription = customerSubscriptionMapper.selectOne(new LambdaQueryWrapper<CustomerSubscription>()
            .eq(CustomerSubscription::getProvider, WECHAT_PROVIDER)
            .eq(CustomerSubscription::getPlatform, WECHAT_MINI_PLATFORM)
            .eq(CustomerSubscription::getAppId, wechatMiniProgramProperties.getAppId())
            .eq(CustomerSubscription::getOpenid, openid)
            .last("limit 1"));
        if (subscription != null) {
            boolean changed = false;
            if (StringUtils.hasText(unionId) && !StringUtils.hasText(subscription.getUnionId())) {
                subscription.setUnionId(unionId);
                changed = true;
            }
            if (StringUtils.hasText(source) && !source.equals(subscription.getSource())) {
                subscription.setSource(source);
                changed = true;
            }
            if (changed) {
                customerSubscriptionMapper.updateById(subscription);
            }
            return subscription;
        }
        subscription = new CustomerSubscription();
        subscription.setCode(CodeGenerator.CUSTOMER_SUBSCRIBE_CODE.getCode());
        subscription.setProvider(WECHAT_PROVIDER);
        subscription.setPlatform(WECHAT_MINI_PLATFORM);
        subscription.setSource(source);
        subscription.setAppId(wechatMiniProgramProperties.getAppId());
        subscription.setOpenid(openid);
        subscription.setUnionId(unionId);

        //新增订阅客户
        customerSubscriptionMapper.insert(subscription);
        return subscription;
    }

    private void updateSubscriptionProfile(CustomerSubscription subscription,
                                           String customerCode,
                                           String nickname,
                                           String avatarUrl,
                                           String accountNo,
                                           String phone,
                                           boolean silentAuthorized,
                                           boolean phoneAuthorized) {
        subscription.setCustomerCode(customerCode);
        if (StringUtils.hasText(nickname)) {
            subscription.setNickname(nickname.trim());
        }
        if (StringUtils.hasText(avatarUrl)) {
            subscription.setAvatarUrl(avatarUrl.trim());
        }
        if (StringUtils.hasText(accountNo)) {
            subscription.setAccountNo(accountNo.trim());
        }
        if (StringUtils.hasText(phone)) {
            subscription.setPhoneNumber(phone.trim());
        }
        LocalDateTime now = LocalDateTime.now();
        if (silentAuthorized) {
            subscription.setSilentAuthorizedAt(subscription.getSilentAuthorizedAt() == null ? now : subscription.getSilentAuthorizedAt());
        }
        if (phoneAuthorized) {
            subscription.setPhoneAuthorizedAt(now);
        }
        subscription.setLastLoginTime(now);
        customerSubscriptionMapper.updateById(subscription);
    }

    private MobileCustomerProfileView buildProfile(Customer customer, CustomerSubscription subscription, String source) {
        MobileCustomerProfileView view = new MobileCustomerProfileView();
        view.setCustomerId(customer.getId());
        view.setCustomerCode(customer.getCode());
        if (subscription != null) {
            view.setCustomerSubscribeId(subscription.getId());
            view.setCustomerSubscribeCode(subscription.getCode());
        }
        view.setName(customer.getName());
        view.setPhone(customer.getPhone());
        view.setSource(source);
        if (subscription != null) {
            view.setOpenid(subscription.getOpenid());
            view.setUnionId(subscription.getUnionId());
            view.setNickname(subscription.getNickname());
            view.setAvatarUrl(subscription.getAvatarUrl());
            view.setWechatNo(subscription.getAccountNo());
            view.setPhoneAuthorized(subscription.getPhoneAuthorizedAt() != null || StringUtils.hasText(customer.getPhone()));
        } else {
            view.setPhoneAuthorized(StringUtils.hasText(customer.getPhone()));
        }
        return view;
    }

    private CustomerSubscription findLatestSubscription(String customerCode) {
        if (!StringUtils.hasText(customerCode)) {
            return null;
        }
        return customerSubscriptionMapper.selectOne(new LambdaQueryWrapper<CustomerSubscription>()
            .eq(CustomerSubscription::getCustomerCode, customerCode.trim())
            .orderByDesc(CustomerSubscription::getLastLoginTime)
            .orderByDesc(CustomerSubscription::getId)
            .last("limit 1"));
    }

    private String resolveRefreshSource(CustomerSubscription subscription) {
        if (subscription != null && StringUtils.hasText(subscription.getSource())) {
            return subscription.getSource().trim();
        }
        return DEFAULT_REFRESH_SOURCE;
    }

    private String resolveRefreshAccount(Customer customer, CustomerSubscription subscription, String subject) {
        if (StringUtils.hasText(subject)) {
            return subject.trim();
        }
        if (subscription != null && StringUtils.hasText(subscription.getOpenid())) {
            return buildWechatAccount(customer.getCode(), subscription.getOpenid());
        }
        if (StringUtils.hasText(customer.getPhone())) {
            return buildCustomerAccount(customer.getCode(), customer.getPhone());
        }
        return "mobile_customer_" + customer.getCode() + "_" + customer.getId();
    }

    private String resolveSource(String source, String defaultSource) {
        return StringUtils.hasText(source) ? source.trim() : defaultSource;
    }

    private String normalizePhone(String phone) {
        if (!StringUtils.hasText(phone)) {
            throw new BizException("error.plugin.customer.phone-number-required");
        }
        return phone.trim();
    }

    private String firstNonBlank(String first, String second) {
        if (StringUtils.hasText(first)) {
            return first;
        }
        return second;
    }

    private String buildCustomerAccount(String customerCode, String phone) {
        return "mobile_customer_" + customerCode + "_" + phone;
    }

    private String buildWechatAccount(String customerCode, String openid) {
        return "wechat_customer_" + customerCode + "_" + openid;
    }

    private MessageSendRequest buildSmsCodeRequest(String phone, String code) {
        Map<String, String> params = new LinkedHashMap<String, String>();
        params.put(SMS_CODE_PARAM_NAME, code);
        return new MessageSendRequest(
            SMS_CODE_TEMPLATE_KEY,
            params,
            Collections.singletonList(MessageChannelRequest.of(MessageChannel.SMS, phone))
        );
    }

    private void verifySmsCode(String phone, String code) {
        if (!StringUtils.hasText(code)) {
            throw new BizException("error.plugin.customer.sms-code-required");
        }
        List<String> envs = Arrays.asList(env.getActiveProfiles());
        if (CollectionUtils.isNotEmpty(envs) && !envs.contains(GlobalConstant.Env.PROD)) {
            redisCacheService.delete(SMS_CODE_CACHE_MODULE, phone);
            return;
        }
        if (isSmsVerifySkipped(phone)) {
            redisCacheService.delete(SMS_CODE_CACHE_MODULE, phone);
            return;
        }
        String normalizedCode = code.trim();
        String cached = redisCacheService.get(SMS_CODE_CACHE_MODULE, phone, String.class);
        if (cached == null) {
            throw new BizException("error.plugin.customer.sms-code-expired");
        }
        if (!cached.equals(normalizedCode)) {
            throw new BizException("error.plugin.customer.sms-code-invalid");
        }
        redisCacheService.delete(SMS_CODE_CACHE_MODULE, phone);
    }

    /**
     * 判断手机号是否命中热刷新配置的跳过验证白名单。
     */
    private boolean isSmsVerifySkipped(String phone) {
        String skipPhones = runtimeConfigStore.get(GlobalConstant.SMS_CODE_SKIP_PHONES_KEY);
        if (!StringUtils.hasText(skipPhones)) {
            return false;
        }
        for (String item : skipPhones.split(",")) {
            if (phone.equals(item.trim())) {
                return true;
            }
        }
        return false;
    }

    private String randomCode(int length) {
        int actualLength = length > 0 ? length : 6;
        StringBuilder builder = new StringBuilder(actualLength);
        for (int i = 0; i < actualLength; i++) {
            builder.append(RANDOM.nextInt(10));
        }
        return builder.toString();
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new BizException(message);
        }
        return value.trim();
    }





    /**
     * 将分享人 userId 解析为客户编码。支持传入 userId 或直接传客户编码。
     */

    @Transactional
    public String resolveSharerCode(String shareCustomerUserId) {
        if (!StringUtils.hasText(shareCustomerUserId)) {
            return null;
        }
        String trimmed = shareCustomerUserId.trim();
        // 如果是纯数字，视为 CustomerBelong.customerUserId，查客户编码
        try {
            long userId = Long.parseLong(trimmed);
            Customer customer = customerDomainService.getById(userId);
            if (customer != null) {
                return customer.getCode();
            }
        } catch (NumberFormatException ignored) {
            // 非数字，直接作为客户编码使用
        }
        return trimmed;
    }

}
