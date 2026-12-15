package com.yoao.plugin.hl.dto.title.dto;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-20 09:22
 **/
@Schema(description = "关联试卷列表返回参数")
@Data
public class RelevancePaperPageDTO extends BaseRequest {
    private static final long serialVersionUID = -7814877033088984829L;

    @Schema(description = "试卷编码")
    private String paperCode;

    @Schema(description = "试卷名称")
    private String paperName;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "答题人数")
    private Integer answerNum;

    @Schema(description = "是否为最新")
    private String isNewest;

    @Schema(description = "1试卷、2问卷、3调研问卷")
    private String paperType;
}
