package com.yoao.boot.common;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * API response object.
 */
@Data
@NoArgsConstructor
@Schema(description = "API响应对象")
public class ApiResponse<T> implements Serializable {

    public static final int CODE_SUCCESS = 0;
    public static final int CODE_FAIL = 1;
    public static final String SUCCESS_MESSAGE = "成功";

    @Schema(description = "返回码", example = "0")
    private Integer returnCode = CODE_FAIL;

    @Schema(description = "返回消息", example = "成功")
    private String returnMsg = "";

    @Schema(description = "时间戳", example = "1717909200000")
    private long timestamp = System.currentTimeMillis();

    @Schema(description = "是否加密", example = "false")
    private Boolean en = Boolean.FALSE;

    @Schema(description = "返回数据")
    private T data;

    public ApiResponse<T> setData(T data) {
        this.data = data;
        this.returnCode = CODE_SUCCESS;
        this.returnMsg = SUCCESS_MESSAGE;
        return this;
    }

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<T>().okData(data);
    }

    public static <T> ApiResponse<T> ok(String message, T data) {
        ApiResponse<T> response = new ApiResponse<T>().okData(data);
        response.setReturnMsg(message);
        return response;
    }

    public static <T> ApiResponse<T> fail(String message) {
        return fail(CODE_FAIL, message);
    }

    public static <T> ApiResponse<T> fail(Integer code, String message) {
        ApiResponse<T> response = new ApiResponse<T>();
        response.setReturnCode(code == null ? CODE_FAIL : code);
        response.setReturnMsg(message);
        response.data = null;
        return response;
    }

    private ApiResponse<T> okData(T data) {
        this.data = data;
        this.returnCode = CODE_SUCCESS;
        this.returnMsg = SUCCESS_MESSAGE;
        return this;
    }
}