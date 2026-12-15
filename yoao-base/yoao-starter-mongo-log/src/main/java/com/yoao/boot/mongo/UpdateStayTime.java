package com.yoao.boot.mongo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/7/20 20:48
 */
@Data
public class UpdateStayTime {
    /**
     * ID。
     */
    private String id;
    /**
     * 停留时间（秒）
     */
    private Integer stayTime;
}
