package com.yoao.plugin.hl.job;

import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.scheduler.handler.JobExecutionContext;
import com.yoao.boot.scheduler.handler.JobHandler;
import com.yoao.plugin.hl.service.order.StudyOrderServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @description: 每分钟跑一次定时取消订单
 * @author cc
 * @date 2026/9/16 14:58
 */
@Component
public class OrderCancelJobHandler implements JobHandler {

    @Autowired
    private StudyOrderServiceImpl studyOrderService;


    @Override
    public String jobKey() {
        return "order.auto-cancel";
    }

    @Override
    public void execute(JobExecutionContext context) {
        studyOrderService.cancelExpiredUnpaidTradeOrder(GlobalConstant.Number.ONE_LONG);
    }
}
