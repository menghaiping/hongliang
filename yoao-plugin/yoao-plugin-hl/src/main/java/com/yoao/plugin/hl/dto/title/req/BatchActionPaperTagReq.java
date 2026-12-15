package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author tdd
 * @data 2026/6/16 14:23
 */
@Data
@Schema(description = "批量处理试卷标签请求参数")
public class BatchActionPaperTagReq extends BaseRequest {
    private static final long serialVersionUID = 2406823908446441056L;
    @Schema(description = "试卷编码")
    private List<String> paperCodes;
    @Schema(description = "标签")
    private List<String> tag;
}
