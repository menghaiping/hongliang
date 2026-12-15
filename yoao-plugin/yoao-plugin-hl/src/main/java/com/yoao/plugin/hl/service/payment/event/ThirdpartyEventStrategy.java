package com.yoao.plugin.hl.service.payment.event;

import com.alibaba.fastjson.JSONObject;
import com.yoao.plugin.hl.entity.payment.ThirdpartyPlatformConfigEntity;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.atomic.AtomicReference;

/**
 * 第三方消息处理策略
 *
 * @Author chengchao
 * @Date 10:00 2023/3/6
 **/
public interface ThirdpartyEventStrategy {

    @Transactional(rollbackFor = Exception.class)
    AtomicReference<String> dealCallBack(JSONObject encryptObject,
                                         AtomicReference<String> callBackResult,
                                         String event,
                                         ThirdpartyPlatformConfigEntity thirdpartyPlatformConfig,
                                         String toUserName);


    Boolean isMatchEvent(String event);
}
