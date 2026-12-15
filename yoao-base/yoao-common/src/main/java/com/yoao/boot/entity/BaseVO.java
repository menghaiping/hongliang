package com.yoao.boot.entity;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Data;

import java.io.Serializable;


@Data
@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class BaseVO implements Serializable {
    private static final long serialVersionUID = -1695850022460957581L;
    private Long id;
}
