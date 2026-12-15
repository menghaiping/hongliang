package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-02-29 17:57
 **/
@Schema(description = "选择题目---智能选题展示题目数量 请求参数")
@Data
public class SmartChoiceTitleShowTitleNum extends BaseRequest {
    private static final long serialVersionUID = -3904800139572399705L;
    @Schema(description = "标签code")
    private List<String> tags;
    @Schema(description = "题型")
    private List<String> titleTypes;
    @Schema(description = "已存在的题目编码")
    private List<String> existTitleCodes;
}
