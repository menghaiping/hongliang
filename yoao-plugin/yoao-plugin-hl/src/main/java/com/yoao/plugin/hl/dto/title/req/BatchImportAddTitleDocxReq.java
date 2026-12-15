package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import com.yoao.plugin.hl.vo.title.AddOptionsInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-07 17:58
 **/
@Schema(description = "批量导入新增题目docx请求参数")
@Data
public class BatchImportAddTitleDocxReq extends BaseRequest {
    private static final long serialVersionUID = 3068029412553190373L;
    @Schema(description = "题型", requiredMode = Schema.RequiredMode.REQUIRED)
    private String titleTypeName;

    @Schema(description = "答案是否固定，仅限常规填空题")
    private String answerIsFixation;

    @Schema(description = "题干名称")
    private String titleStemName;

    @Schema(description = "答案")
    private List<String> answers;

    @Schema(description = "解析")
    private String analysis;

    @Schema(description = "选项")
    private List<AddOptionsInfo> options;

    @Schema(description = "关键字")
    private String kernelKeyword;

    @Schema(description = "得分标准")
    private Integer scoreStandard;

    @Schema(description = "归属分组")
    private String belongGroupName;
}
