package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-07 10:44
 **/
@Schema(description = "标记为未解决请求参数")
@Data
public class FlagNotSolveStatusReq extends BaseRequest {
    private static final long serialVersionUID = -8305792371286417118L;
    @Schema(description = "问卷跟踪编码")
    private String questionTrackingCode;
    @Schema(description = "排序")
    private Integer sort;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "备注")
    private String remark;
}
