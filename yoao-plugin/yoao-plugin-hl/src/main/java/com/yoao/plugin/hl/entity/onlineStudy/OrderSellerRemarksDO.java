package com.yoao.plugin.hl.entity.onlineStudy;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 订单备注
 * </p>
 *
 * @author xl
 * @since 2020-11-25
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_order_seller_remarks")
@Tag(name = "OrderSellerRemarksDO对象", description = "订单备注")
public class OrderSellerRemarksDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单编号")
    @TableField(value = "order_code")
    private String orderCode;

    @Schema(description = "商户订单编号")
    @TableField(value = "order_trade_code")
    private String orderTradeCode;

    @Schema(description = "备注内容")
    @TableField(value = "content")
    private String content;

    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private Long createBy;

    @Schema(description = "最后操作人")
    @TableField(value = "update_by")
    private Long updateBy;


}
