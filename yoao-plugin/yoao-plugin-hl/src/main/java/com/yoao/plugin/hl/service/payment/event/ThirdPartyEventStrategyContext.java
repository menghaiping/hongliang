package com.yoao.plugin.hl.service.payment.event;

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
public class ThirdPartyEventStrategyContext {

    @Autowired
    private List<ThirdpartyEventStrategy> thirdpartyEventStrategyList;

    /**
     * @param event
     * @return {@link ThirdPartyEventStrategyContext}
     * @description: 根据微信消息event匹配策略
     * @author cc
     * @date 2025/7/2 16:04
     */
    public ThirdpartyEventStrategy buildEvent(String event) {
        for (ThirdpartyEventStrategy thirdpartyEventStrategy : thirdpartyEventStrategyList) {
            if (thirdpartyEventStrategy.isMatchEvent(event)) {
                return thirdpartyEventStrategy;
            }
        }
        log.error("当前event类型不支持:{}", event);
        //throw new BusinessException(ErrorCodeEnum.GL_103, MessageSource.getMessage("third.party.event.not.exist", event));
        return null;
    }

}
