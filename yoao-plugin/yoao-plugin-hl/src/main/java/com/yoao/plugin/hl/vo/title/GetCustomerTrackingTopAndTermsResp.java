package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Data;

/**
 * &#064;description:
 * {@code @author:} lf
 * <p>
 * &#064;create:  2025-03-11 08:52
 **/
@Schema(description = "客户问题统计top10")
@Data
public class GetCustomerTrackingTopAndTermsResp implements Serializable {
    private static final long serialVersionUID = 6330625268474254140L;

    @Schema(description = "与之关联的问题")
    private List<GetCustomerTrackingTopResp> getCustomerTrackingTopResps;

    @Schema(description = "使用分词集合,key词,该词出现数量")
    private Map<String, Integer> termsMap = new HashMap<>();

}
