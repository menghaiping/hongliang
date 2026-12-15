package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 功能描述
 *
 * @author xl
 * @date 2021/1/21 10:29
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Tag(name="获取线上课程权益请求参数")
public class GetOnlineStudyEquityReq extends BaseRequest {

    private static final long serialVersionUID = 3570306557713951491L;

    @Schema(description = "权益人客户编号")
    private String equityCustomerCode;

    @Schema(description = "专栏编号")
    private String columnCode;

    @Schema(description = "线上学习编号")
    private List<String> onlineStudyCodes;

    public GetOnlineStudyEquityReq() {
    }

    public GetOnlineStudyEquityReq(String equityCustomerCode, List<String> onlineStudyCodes) {
        this.equityCustomerCode = equityCustomerCode;
        this.onlineStudyCodes = onlineStudyCodes;
    }
}
