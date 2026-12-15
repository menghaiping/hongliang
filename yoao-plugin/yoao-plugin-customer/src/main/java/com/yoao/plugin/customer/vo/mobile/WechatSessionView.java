package com.yoao.plugin.customer.vo.mobile;

import lombok.Data;

@Data
public class WechatSessionView {

    private String openid;

    private String unionId;

    private String sessionKey;
}
