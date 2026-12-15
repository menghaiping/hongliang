package com.yoao.boot.exception;

import com.yoao.boot.common.ApiResponse;
import lombok.Getter;

import java.util.Arrays;

/**
 * Business exception with an optional error code.
 */
public class BizException extends RuntimeException {

    private final Integer code;
    private final Object[] messageArgs;

    public BizException(String message) {
        super(message);
        this.code = ErrorCodeEnum.COMMON_ERROR_CODE.code();
        this.messageArgs = null;
    }

    public BizException(String message, Object... messageArgs) {
        super(message);
        this.code = ErrorCodeEnum.COMMON_ERROR_CODE.code();
        this.messageArgs = messageArgs == null ? null : Arrays.copyOf(messageArgs, messageArgs.length);
    }

    public BizException(Integer code, String message) {
        super(message);
        this.code = code;
        this.messageArgs = null;
    }

    public BizException(Integer code, String message, Object... messageArgs) {
        super(message);
        this.code = code;
        this.messageArgs = messageArgs == null ? null : Arrays.copyOf(messageArgs, messageArgs.length);
    }

    public Integer getCodeOrDefault() {
        return code == null ? ApiResponse.CODE_FAIL : code;
    }

    public Object[] getMessageArgs() {
        return messageArgs == null ? null : Arrays.copyOf(messageArgs, messageArgs.length);
    }
}
