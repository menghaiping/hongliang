package com.yoao.plugin.hl.service.order;

import com.yoao.plugin.hl.service.payment.event.ThirdpartyEventStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 根据微信消息event匹配策略
 *
 * @Author chengchao
 * @Date 15:47 2024/3/29
 **/
@Component
@Slf4j
public class OrderStrategyContext {

    @Autowired
    private List<OrderStrategy> orderStrategyList;

    /**
     * @param tradeType
     * @return {@link OrderStrategyContext}
     * @description: 根据微信消息event匹配策略
     * @author cc
     * @date 2025/7/2 16:04
     */
    public OrderStrategy buildTradeType(String tradeType) {
        for (OrderStrategy orderStrategy : orderStrategyList) {
            if (orderStrategy.isMatchTradeType(tradeType)) {
                return orderStrategy;
            }
        }
        log.error("当前tradeType类型不支持:{}", tradeType);
        //throw new BusinessException(ErrorCodeEnum.GL_103, MessageSource.getMessage("third.party.event.not.exist", event));
        return null;
    }

}
