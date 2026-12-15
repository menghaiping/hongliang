package com.yoao.boot.mongo;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.entity.BaseEntity;
import lombok.Data;
import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;

/**
 * @author tdd
 * @data 2026/7/16 15:27
 */
@Data
public class FootprintDocument {
    /**
     * ID。
     */
    @Id
    private String id;

    /**
     * 用户ID。
     */
    private Long userId;
    /**
     * 模块 父：17841870169040001062807
     */
    private String module;
    /**
     * 停留时间（秒）
     */
    private Integer stayTime;
    /**
     * 业务编码（订单code、老师code、课程商品code...）
     */
    private String businessCode;
    /**
     * 校区编码
     */
    private String belongCampus;
    /**
     * 创建at。
     */
    private LocalDateTime createTime;

    /**
     * 客户编码
     */
    private String customerCode;
}
