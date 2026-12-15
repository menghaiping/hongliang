package com.yoao.plugin.hl.dto.order;


import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author cc
 * @description: 新增订单请求参数-音视频/专栏
 * @date 2026/9/16 14:01
 */
@Getter
@Setter
@ToString
@Tag(name = "新增订单请求参数-音视频/专栏")
public class AddStudyOrderReq extends AddOrderCurrentReq {

    private static final long serialVersionUID = -6166511984085167671L;

    @Schema(description = "产品类型,code:116000632470668888732883", required = true)
    private String productType;

}
