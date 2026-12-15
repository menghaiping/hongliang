package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/11/6 17:15
 */

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2025-11-06 17:15
 **/
@Schema(description = "保存客户答案请求参数")
@Data
public class SaveCustomerVoteAnswerReq extends BaseRequest {
    @Schema(description = "问卷编码")
    private String voteCode;
    @Schema(description = "问卷版本")
    private String voteVersionsCode;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "答题入口编码")
    private String entranceCode;
    @Schema(description = "答题入口来源 父：117241388026158888999898")
    private String entranceSource;
    @Schema(description = "答题用时")
    private Long useTime;
    @Schema(description = "客户选项")
    private List<SaveCustomerOptionsInfo> customerOptionsInfos;
    @Schema(description = "系统终端编码")
    private String terminalCode;
}
