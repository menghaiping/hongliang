package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/6/11 9:57
 */
@Data
@Schema(description = "批量更新题目分组请求参数")
public class BatchUpdateTitleBelongGroupReq extends BaseRequest {
    @Schema(description = "题目编码列表")
    private List<String> titleCodes;
    @Schema(description = "分组编码")
    private String belongGroup;
}
