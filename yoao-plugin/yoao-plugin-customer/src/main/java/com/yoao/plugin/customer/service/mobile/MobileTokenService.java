package com.yoao.plugin.customer.service.mobile;

import com.yoao.boot.auth.TokenSession;
import com.yoao.boot.auth.TokenSessionService;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.cache.RequestSecretCacheService;
import com.yoao.plugin.customer.config.MobileRuntimeProperties;
import com.yoao.plugin.customer.vo.mobile.MobileCustomerProfileView;
import com.yoao.plugin.customer.vo.mobile.MobileLoginResponse;
import java.util.Collections;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MobileTokenService {

    private static final String CUSTOMER_PERMISSION = "mobile:customer";

    @Autowired
    private TokenSessionService tokenSessionService;

    @Autowired
    private RequestSecretCacheService requestSecretCacheService;

    @Autowired
    private MobileRuntimeProperties mobileRuntimeProperties;

    public MobileLoginResponse issueCustomerToken(Long customerId,
                                                  String account,
                                                  String loginType,
                                                  MobileCustomerProfileView customerProfile) {
        return issueCustomerToken(customerId, account, loginType, customerProfile, mobileRuntimeProperties.getJwtTtlMinutes());
    }

    public MobileLoginResponse issueCustomerToken(Long customerId,
                                                  String account,
                                                  String loginType,
                                                  MobileCustomerProfileView customerProfile,
                                                  long accessTtlMinutes) {
        long ttlMinutes = accessTtlMinutes > 0 ? accessTtlMinutes : mobileRuntimeProperties.getJwtTtlMinutes();
        long refreshTtlMinutes = Math.max(mobileRuntimeProperties.getJwtRefreshTtlMinutes(), ttlMinutes);
        TokenSession accessSession = buildCustomerSession(TokenSession.ACCESS, customerId, account, loginType, ttlMinutes, customerProfile);
        TokenSession refreshSession = buildCustomerSession(TokenSession.REFRESH, customerId, account, loginType, ttlMinutes, customerProfile);
        TokenSessionService.TokenPair tokenPair = tokenSessionService.issueLoginSession(accessSession, ttlMinutes, refreshSession, refreshTtlMinutes);
        String secretKey = requestSecretCacheService.issueSecretKey(tokenPair.getAccessToken(), ttlMinutes);
        return new MobileLoginResponse(tokenPair.getAccessToken(), "Bearer", ttlMinutes, secretKey, tokenPair.getRefreshToken(), refreshTtlMinutes, customerProfile);
    }

    private TokenSession buildCustomerSession(String tokenUse,
                                              Long customerId,
                                              String account,
                                              String loginType,
                                              long accessTtlMinutes,
                                              MobileCustomerProfileView customerProfile) {
        Long resolvedCustomerId = customerProfile != null && customerProfile.getCustomerId() != null
            ? customerProfile.getCustomerId()
            : customerId;
        TokenSession session = new TokenSession(
            AuthSystemType.MOBILE,
            tokenUse,
            resolvedCustomerId,
            account,
            loginType,
            accessTtlMinutes,
            Collections.singleton(CUSTOMER_PERMISSION)
        );
        session.setCustomerId(resolvedCustomerId);
        if (customerProfile != null) {
            session.setCustomerCode(customerProfile.getCustomerCode());
            session.setCustomerSubscribeId(customerProfile.getCustomerSubscribeId());
            session.setCustomerSubscribeCode(customerProfile.getCustomerSubscribeCode());
        }
        return session;
    }
}
