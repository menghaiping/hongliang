package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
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
public class GetCustomerTrackingTopResp implements Serializable,Comparable<GetCustomerTrackingTopResp> {
    private static final long serialVersionUID = 6330625268474254140L;

    @Schema(description = "客户问题")
    private String QuestionName;

    @Schema(description = "客户编码")
    private String customerCode;

    @Schema(description = "与之关联的问题")
    private List<GetCustomerTrackingTopResp> childrenList;

    @Schema(description = "后端使用分词集合,key词,该词出现数量", hidden = true)
    private Map<String, Integer> termsMap;

    @Override
    public int compareTo(GetCustomerTrackingTopResp o) {
        int thisSize = this.childrenList == null ? 0 : this.childrenList.size();
        int otherSize = o.childrenList == null ? 0 : o.childrenList.size();
        return otherSize - thisSize;
    }
}
