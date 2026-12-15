package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-27 10:22
 **/
@Schema(description = "提交客户试卷请求参数")
@Data
public class SubmitCustomerPaperReq extends BaseRequest {
    private static final long serialVersionUID = 983213619143252649L;
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "试卷版本")
    private String paperVersionsCode;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;
    @Schema(description = "答题入口编码")
    private String entranceCode;
    @Schema(description = "答题入口来源 父：117241388026158888999898")
    private String entranceSource;
    @Schema(description = "答题用时")
    private Long useTime;
    @Schema(description = "客户题目答案")
    private List<SubmitCustomerTitleInfo> submitCustomerTitleInfos;
    @Schema(description = "系统终端编码")
    private String terminalCode;
    @Schema(description = "分享人id")
    private Long shareCustomerUserId;
}
