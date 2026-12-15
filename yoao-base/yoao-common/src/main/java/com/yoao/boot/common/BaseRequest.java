package com.yoao.boot.common;

import com.google.common.collect.Maps;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.cglib.beans.BeanMap;

import java.util.Map;

/**
 * 基础请求对象。
 */
@Data
@Schema(description = "请求基础类")
public class BaseRequest {

    /**
     * 时间戳。
     */
    @Schema(description = "请求时间戳，单位为秒", example = "1717909200")
    private Long timestamp;

    /**
     * 。
     */
    @Schema(description = "请求签名", example = "7f138a09169b250e9dcb378140907378")
    private String signature;

    /**
     * 。
     */
    @Schema(description = "请求随机串", example = "8f6a2d14c8b94a87")
    private String nonce;


    @Schema(description = "用户id", example = "11")
    private Long userId;



    public Map<String, Object> toBeanMap() {
        Map<String, Object> map = Maps.newHashMap();
        BeanMap.create(this).forEach((k, v) -> {
            map.put(k.toString(), v);
        });
        return map;
    }

    public Map<String, Object> toBeanMapNotNull() {
        Map<String, Object> map = Maps.newHashMap();
        BeanMap.create(this).forEach((k, v) -> {
            if (v != null)
                map.put(k.toString(), v);
        });
        return map;
    }
}
