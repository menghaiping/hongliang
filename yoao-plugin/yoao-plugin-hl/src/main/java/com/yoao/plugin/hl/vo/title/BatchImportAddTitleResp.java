package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-04 15:20
 **/
@Schema(description = "批量导入新增题目返回参数")
@Data
public class BatchImportAddTitleResp implements Serializable {
    private static final long serialVersionUID = 1876151723125602370L;

    @Schema(description = "题目数量")
    private Integer titleNum;

    @Schema(description = "错误数量")
    private Integer errorNum;

    @Schema(description = "题目信息")
    private List<ImportAddTitleResp> importAddTitleRespList;
}
