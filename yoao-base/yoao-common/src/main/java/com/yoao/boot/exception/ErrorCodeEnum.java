package com.yoao.boot.exception;

/**
 * @Auther: admin
 * @Date: 2026/6/30 14:39
 * @Description: ErrorCodeEnum 异常编码枚举
 */
public enum ErrorCodeEnum {

    PARAM_ERROR_CODE(-100, "参数异常"),

    COMMON_ERROR_CODE(-103, "通用失败编码");


    private final int code;
    private final String desc;

    /**
     * desc string.
     *
     * @return the string
     */
    public String desc() {
        return desc;
    }

    /**
     * Code int.
     *
     * @return the int
     */
    public int code() {
        return code;
    }

    ErrorCodeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
