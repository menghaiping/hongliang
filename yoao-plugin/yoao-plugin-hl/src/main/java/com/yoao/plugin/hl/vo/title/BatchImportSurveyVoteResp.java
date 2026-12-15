package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/15 11:25
 */
@Schema(description = "调研问卷批量导入返回参数")
@Data
public class BatchImportSurveyVoteResp implements Serializable {
    private static final long serialVersionUID = 1023823429536216072L;

    @Schema(description = "导入总数量")
    private Integer totalNum;

    @Schema(description = "错误数量")
    private Integer errorNum;

    @Schema(description = "导入明细信息")
    private List<ImportSurveyVoteInfoResp> importInfoList;
}
