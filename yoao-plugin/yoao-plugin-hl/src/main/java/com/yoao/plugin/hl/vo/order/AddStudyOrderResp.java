package com.yoao.plugin.hl.vo.order;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * C端-新增订单返回参数-音视频/专栏
 *
 * @author xl
 * @date 2020/12/1 14:27
 */
@Getter
@Setter
@ToString
@Tag(name = "C端-新增订单返回参数-音视频/专栏")
public class AddStudyOrderResp extends AddOrderCurrentResp implements Serializable {

    private static final long serialVersionUID = -4864150649157217851L;

    @Schema(description = "订单编号")
    private String orderCode;
}
