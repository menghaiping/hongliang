package com.yoao.plugin.hl.controller.payment;

import com.alibaba.fastjson.JSONObject;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.pay.constanst.PaymentConstant;
import com.yoao.boot.pay.entity.PaymentNotifyLogEntity;
import com.yoao.boot.pay.request.PayNotifyEntity;
import com.yoao.boot.pay.service.PayService;
import com.yoao.boot.pay.service.impl.PayServiceContext;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.hl.service.payment.PaymentLogServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

/**
 * 支付相关功能
 *
 * @author oy
 * @since 2021-01-13
 */
@RestController
@RequestMapping("/api/pay")
@Tag(name = "pay - 支付中心")
@Slf4j
public class PaymentController extends BaseController {

    @Autowired
    private PayServiceContext payServiceContext;
    @Autowired
    private PaymentLogServiceImpl paymentLogService;


    @PostMapping(value = "/notify/{payType}")
    @Operation(summary = "支付成功通知")
    @AuthSystem(sign = false, login = false, timestamp = false)
    public String notify(HttpServletRequest request, @PathVariable("payType") String payType, @RequestBody String postBody, @RequestHeader Map<String, String> heads) {
        log.info("支付回调请求, 支付类型:{},支付返回参数:{},heads:{}", payType, postBody, heads);
        PayNotifyEntity notify = null;
        PaymentNotifyLogEntity paymentNotifyLogDO = new PaymentNotifyLogEntity();
        paymentNotifyLogDO.setPayType(payType);
        paymentNotifyLogDO.setPostBody(postBody);
        paymentNotifyLogDO.setHeads(JSONObject.toJSONString(heads));
        paymentNotifyLogDO.setNotifyTime(LocalDateTime.now());
        try {
            PayService payService = payServiceContext.getPayService(payType);
            if (Objects.nonNull(payService)) {
                notify = payService.notify(postBody, payType, heads);
                //返回日志
                paymentNotifyLogDO.setTradeCode(notify.getTradeNo());
                paymentNotifyLogDO.setOutTradeCode(notify.getPayNo());
                paymentNotifyLogDO.setNotifyResult(JSONObject.toJSONString(notify));
                return notify.getNotifyResult();
            }
        } catch (Exception e) {
            paymentNotifyLogDO.setErrorMsg(e.getMessage());
            log.error("回调失败,错误原因:", e);
        } finally {
            //保存回调日志
            paymentLogService.addNotifyLog(paymentNotifyLogDO);
        }
        return PaymentConstant.STATUS_PAY_FAIL;
    }

}
