package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-04 17:37
 **/
@Schema(description = "批量导入新增题目请求参数")
@Data
public class BatchImportAddTitleReq extends BaseRequest {
    private static final long serialVersionUID = 2302850407649298128L;

    @Schema(description = "题型", requiredMode = Schema.RequiredMode.REQUIRED)
    private String titleTypeName;

    @Schema(description = "归属分组")
    private String belongGroupName;

    @Schema(description = "题干名称")
    private String titleStemName;

    @Schema(description = "答案")
    private String answer;

    @Schema(description = "解析")
    private String analysis;

    @Schema(description = "选项")
    private List<String> options;
}
