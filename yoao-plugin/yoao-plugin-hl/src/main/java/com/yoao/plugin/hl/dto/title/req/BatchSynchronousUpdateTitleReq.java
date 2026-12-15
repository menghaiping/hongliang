package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-19 17:36
 **/
@Schema(description = "批量同步更新试题")
@Data
public class BatchSynchronousUpdateTitleReq extends BaseRequest {
    private static final long serialVersionUID = -9087896633187129645L;
    @Schema(description = "题目编码")
    private String titleCode;
    @Schema(description = "试卷、问卷、调研问卷编码")
    private List<String> paperOrVoteCodes;
}
