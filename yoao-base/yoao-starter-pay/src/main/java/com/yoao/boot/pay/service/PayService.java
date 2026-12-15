package com.yoao.boot.pay.service;


import com.yoao.boot.pay.request.PayNotifyEntity;
import com.yoao.boot.pay.request.PayReq;
import com.yoao.boot.pay.response.PayResp;

import java.util.Map;

/**
 * <p>支付公共接口</p>
 *
 * @author: oy
 * @date: 2021年1月15日 下午1:37:05
 */
public interface PayService {

    /**
     * @param payReq
     * @return {@link PayResp}
     * @description: 发起支付方法
     * @author cc
     * @date 2026/9/10 10:26
     */
    PayResp payment(PayReq payReq);

    /**
     * @param payType
     * @return {@link boolean}
     * @description: 支付组件适配，根据支付类型自动匹配进行支付或者退款的组件
     * @author cc
     * @date 2026/9/10 10:26
     */
    boolean supports(String payType);

    boolean supportRefund();


    /**
     * @param postBody
     * @param payType
     * @param heads
     * @return {@link PayNotifyEntity}
     * @description: 支付回调方法，产生支付后，由第三方支付回调调用的方法
     * @author cc
     * @date 2026/9/10 14:09
     */
    PayNotifyEntity notify(String postBody, String payType, Map<String, String> heads);
}
