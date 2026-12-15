package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;

/**
 * 线上课程订单产品详情DTO
 *
 * @author xl
 * @date 2021/1/12 13:40
 */
@Data
@Tag(name = "线上课程订单产品详情DTO")
public class GetStudyOrderProductDetailView implements Serializable {

    private static final long serialVersionUID = -3840354110814391489L;

    @Schema(description = "产品名称")
    private String productName;

    @Schema(description = "产品编号")
    private String productCode;

    @Schema(description = "产品主图")
    private String productImg;

    @Schema(description = "产品价格")
    private Integer unitPrice;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "微信道具id")
    private String productId;

}
