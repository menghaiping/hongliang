package com.yoao.boot.pay.service.session;


/**
 * @author cc
 * @description:
 * @date 2026/9/10 13:21
 */
public interface SessionTokenService {

    String getSessionKey(String code);

    String getWechatMiniAccessToken();

}
