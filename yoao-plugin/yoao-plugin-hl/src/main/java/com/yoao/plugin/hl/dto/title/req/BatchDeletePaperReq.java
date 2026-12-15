package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-21 10:53
 **/
@Schema(description = "批量删除试卷请求参数")
@Data
public class BatchDeletePaperReq extends BaseRequest {
    private static final long serialVersionUID = -4979355614800060157L;
    @Schema(description = "试卷编码")
    private List<String> paperCodes;
}
