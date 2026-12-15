package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-02 15:34
 **/
@Schema(description = "修改问题状态请求参数")
@Data
public class UpdateQuestionStatusReq extends BaseRequest {
    private static final long serialVersionUID = 4048409526549701058L;
    @Schema(description = "问卷跟踪编码")
    private String questionTrackingCode;
    @Schema(description = "排序")
    private Integer sort;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "标记人编码", hidden = true)
    private String customerCode;
    @Schema(description = "备注")
    private String remark;

}
