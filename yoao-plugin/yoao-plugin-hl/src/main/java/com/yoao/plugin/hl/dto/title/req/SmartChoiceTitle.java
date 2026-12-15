package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-21 13:50
 **/
@Schema(description = "选择题目---智能选题 请求参数")
@Data
public class SmartChoiceTitle extends BaseRequest {
    private static final long serialVersionUID = -3137048088699783073L;
    @Schema(description = "题目标签")
    private List<String> tags;
    @Schema(description = "题型")
    private List<String> titleTypes;
    @Schema(description = "题目数量")
    private Integer titleNum;
    @Schema(description = "分值")
    private Integer score;
    @Schema(description = "已存在的题目编码")
    private List<String> existTitleCodes;
}
