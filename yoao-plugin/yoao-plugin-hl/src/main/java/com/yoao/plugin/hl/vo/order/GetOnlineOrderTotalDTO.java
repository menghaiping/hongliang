package com.yoao.plugin.hl.vo.order;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import org.springframework.data.domain.PageRequest;

import java.io.Serializable;

/**
 * @Author: yqp
 * @Date: 2021/1/4 10:42
 */
@Data
@Tag(name = "查询线上课程订单统计数据")
public class GetOnlineOrderTotalDTO implements Serializable {
    private static final long serialVersionUID = 4307724539486261696L;

    @Schema(description = "订单总金额")
    private Long realTotalAmount;

    @Schema(description = "购买总数量")
    private Integer buyTotalNum;

}
