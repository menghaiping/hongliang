package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author tdd
 * @data 2026/6/12 13:19
 */
@Schema(description = "批量更新试卷归属组 批量请求参数")
@Data
public class BatchUpdatePaperBelongGroupReq extends BaseRequest {
    private static final long serialVersionUID = 1972793945284285087L;
    @Schema(description = "试卷编码列表")
    private List<String> paperCodes;
    @Schema(description = "分组编码")
    private String belongGroup;
}
