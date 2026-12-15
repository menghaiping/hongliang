package com.yoao.boot.pay.response;

import com.yoao.boot.pay.constanst.PaymentConstant;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.io.Serializable;

@Tag(name = "处理返回对象,客户端需要处理异常")
public class Response implements Serializable {

    @Schema(description = "错误码(默认0:成功;非零失败)")
    public int resultCode = -1;

    @Schema(description = "错误信息")
    public String resultMsg = PaymentConstant.STATUS_PAY_FAIL;

    public int getResultCode() {
        return resultCode;
    }

    public Response setResultCode(int resultCode) {
        this.resultCode = resultCode;
        return this;
    }

    public String getResultMsg() {
        return resultMsg;
    }

    public Response setResultMsg(String resultMsg) {
        this.resultMsg = resultMsg;
        return this;
    }

    public Response(int resultCode, String resultMsg) {
        super();
        this.resultCode = resultCode;
        this.resultMsg = resultMsg;
    }

    public Response() {
        super();
    }

}
