package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-24 17:55
 **/
@Schema(description = "提交投票结果请求参数")
@Data
public class SubmitVoteResultReq extends BaseRequest {
    private static final long serialVersionUID = -878679299157949344L;
    @Schema(description = "问卷编码")
    private String voteCode;
    @Schema(description = "问卷版本")
    private String voteVersionsCode;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;
    @Schema(description = "答题入口编码")
    private String entranceCode;
    @Schema(description = "答题入口来源 父：117241388026158888999898")
    private String entranceSource;
    @Schema(description = "答题用时")
    private Long useTime;
    @Schema(description = "客户选项")
    private List<CustomerOptionsInfo> customerOptionsInfos;
    @Schema(description = "分享人编码")
    private String shareCustomerCode;
    @Schema(description = "分享人id")
    private Long shareCustomerUserId;
    @Schema(description = "系统终端编码")
    private String terminalCode;
}
