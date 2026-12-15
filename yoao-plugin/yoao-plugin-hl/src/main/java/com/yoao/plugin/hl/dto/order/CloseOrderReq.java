package com.yoao.plugin.hl.dto.order;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author cc
 * @description:
 * @date 2026/9/16 14:00
 */
@Data
@Tag(name = "关闭订单订单请求参数")
public class CloseOrderReq extends BaseRequest implements Serializable {

    private static final long serialVersionUID = -6166511984085167671L;

    @Schema(description = "交易编号", required = true)
    private List<String> orderTradeCodeList;

    @Schema(description = "关闭备注")
    private String closeRemark;

}
