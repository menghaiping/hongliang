package com.yoao.plugin.hl.service.order;

/**
 * 订单处理策略
 *
 * @Author chengchao
 * @Date 10:00 2023/3/6
 **/
public interface OrderStrategy {

    Boolean isMatchTradeType(String tradeType);

    Boolean processAddRight(String orderTradeCode);
}
