package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * <p>
 * 移动端-专栏列表请求参数
 * </p>
 *
 * @since 2026-10-13
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
@Tag(name = "移动端-专栏列表请求参数")
public class GetCustomerOnlineStudyColumnPageReq extends PageRequest {

    private static final long serialVersionUID = 1L;
    @Schema(description = "客户编码")
    private String customerCode;

    @Schema(description = "学科（类别）编码")
    private String categoryCode;

    @Schema(description = "课程名称（搜索框）")
    private String title;

    @Schema(description = "排序方式：heat-热度（总学习次数，默认）、price-价格、time-上线时间")
    private String sortBy;

}
