package com.yoao.plugin.hl.mapper.customer;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CustomerBelongParam {
    private String code;
    private String belongEmployeeCode;
    private String belongEmployeeName;
    private String belongEmployeeType;
    private String belongLockStatus;
    private String orgCode;
    private LocalDateTime lockStartTime;
}
