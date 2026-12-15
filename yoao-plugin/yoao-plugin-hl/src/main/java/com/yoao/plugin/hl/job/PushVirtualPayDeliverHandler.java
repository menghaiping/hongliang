package com.yoao.plugin.hl.job;

import com.yoao.boot.common.CodeListCanNullRequest;
import com.yoao.boot.scheduler.handler.JobExecutionContext;
import com.yoao.boot.scheduler.handler.JobHandler;
import com.yoao.plugin.hl.service.category.CategoryDisplayServiceImpl;
import com.yoao.plugin.hl.service.payment.ThirdpartyPlatformOrderServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 推送虚拟支付未发货
 */
@Component
public class PushVirtualPayDeliverHandler implements JobHandler {

    @Autowired
    private ThirdpartyPlatformOrderServiceImpl thirdPartyPlatformOrderService;


    @Override
    public String jobKey() {
        return "thirdParty.Platform.order.deliver";
    }

    @Override
    public void execute(JobExecutionContext context) {
        thirdPartyPlatformOrderService.pushVirtualPayDeliverInfo(new CodeListCanNullRequest());
    }
}
