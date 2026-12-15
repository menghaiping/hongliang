package com.yoao.plugin.hl.vo.order;

import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * @author wu
 * @since 2020-12-28
 */
@Getter
@Setter
@ToString
@Tag(name = "订单备注-返回参数")
public class OrderSellerRemarksDTO extends BaseEntity {

    @Schema(description = "创建人名字")
    private String createByName;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "创建时间")
    private LocalDateTime gmtCreate;

    @Schema(description = "备注内容")
    private String content;

    @Schema(description = "true:是本人的备注")
    private Boolean isMyRemarks;


}
