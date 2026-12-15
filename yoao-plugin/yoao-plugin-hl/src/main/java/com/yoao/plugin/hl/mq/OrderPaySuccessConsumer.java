package com.yoao.plugin.hl.mq;

import com.alibaba.fastjson.JSON;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.mq.MessagePayload;
import com.yoao.boot.pay.request.PayNotifyEntity;
import com.yoao.boot.utils.DateUtil;
import com.yoao.plugin.hl.service.payment.OrderTradeDtlServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 订单完成消息消费者。
 */
@Component
@RocketMQMessageListener(
        topic = "order-topic",
        consumerGroup = "order-success-consumer",
        selectorExpression = "order-pay-success"
)
@Slf4j
public class OrderPaySuccessConsumer implements RocketMQListener<MessagePayload<String>> {

    @Autowired
    private OrderTradeDtlServiceImpl orderTradeDtlService;

    @Override
    public void onMessage(MessagePayload<String> message) {
        String content = message.getBody();
        log.info("已监听到支付中心支付成功的mq消息，流程返回的内容为:{}", content);
        String startTime = DateUtil.localDateToString(LocalDateTime.now(), DateUtil.PATTERN_DATETIME);
        if (StringUtils.isNotBlank(content)) {
            PayNotifyEntity notifyEntity = JSON.parseObject(content, PayNotifyEntity.class);
            log.info("回调交易明细单号:{}", notifyEntity.getTradeNo());
            try {
                orderTradeDtlService.payNotify(notifyEntity);
            } catch (Exception e) {
                log.error("支付通知逻辑失败,交易明细单号:{},详细", notifyEntity.getTradeNo(), e);
                //记录回调异常信息
                log.info("记录回调异常信息开始:tradeNo{}", notifyEntity.getTradeNo());
                orderTradeDtlService.processPayNotifyError(notifyEntity.getTradeNo(), startTime, e.getMessage());
                log.info("记录回调异常信息结束......");
                throw new BizException("支付回调通知处理逻辑失败,详细{0}", e.getMessage());
            }
        }
    }
}
