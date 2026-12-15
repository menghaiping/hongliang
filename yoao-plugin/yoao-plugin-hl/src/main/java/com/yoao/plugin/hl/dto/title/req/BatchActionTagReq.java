package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-20 08:46
 **/
@Schema(description = "批量处理标签请求参数")
@Data
public class BatchActionTagReq extends BaseRequest {
    private static final long serialVersionUID = -5438340949736764183L;
    @Schema(description = "题目编码")
    private List<String> titleCodes;
    @Schema(description = "标签")
    private List<String> tag;
}
