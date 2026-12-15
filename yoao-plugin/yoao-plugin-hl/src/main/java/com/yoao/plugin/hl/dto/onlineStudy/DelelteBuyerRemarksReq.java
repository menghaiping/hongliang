package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <p>
 * 删除买家备注
 * </p>
 *
 * @author Cilen.Xu
 * @since 2020-12-01 11:26
 */
@Getter
@Setter
@ToString
@Tag(name = "删除买家备注请求参数")
public class DelelteBuyerRemarksReq extends BaseRequest {
    private static final long serialVersionUID = -4864150649157217851L;

    @Schema(description = "订单备注id", required = true)
    private Long orderRemarkId;

    @Schema(description = "订单号", required = true)
    private String orderCode;

}
