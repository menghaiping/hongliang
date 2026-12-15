
package com.yoao.boot.pay.service.impl;

import com.yoao.boot.pay.service.PayService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 支付组件上下文
 *
 * @author: oy
 * @since 2021-1-13
 */
@Slf4j
@Component
public class PayServiceContext {


    @Autowired
    private List<PayService> payServiceList;


    private final Map<String, Boolean> supportRefundMap = new HashMap<>();


    /**
     * 适配支付方式
     *
     * @author: oy
     * @since 2021年1月13日
     */
    public PayService getPayService(String payType) {
        if (CollectionUtils.isEmpty(payServiceList)) {
            log.debug("请求支付方式为空");
            return null;
        }

        for (PayService payService : this.payServiceList) {
            if (payService.supports(payType)) {
                log.debug("支付适配组件:{}", payService);
                return payService;
            }
        }
        return null;
    }

    /**
     * 支付方式是否支持退款
     *
     * @param payType
     * @return
     * @author oy
     */
    public boolean isSupportRefund(String payType) {
        if (CollectionUtils.isEmpty(payServiceList)) {
            log.debug("请求支付方式为空，类型:{}", payType);
            return false;
        }

        if (supportRefundMap.containsKey(payType)) {
            return supportRefundMap.get(payType);
        }

        for (PayService payService : this.payServiceList) {
            if (payService.supports(payType)) {
                supportRefundMap.put(payType, payService.supportRefund());
                return payService.supportRefund();
            }
        }
        return false;
    }


}
