package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-12 13:05
 **/
@Schema(description = "复制试卷请求参数")
@Data
public class CopyPaperReq extends BaseRequest {
    private static final long serialVersionUID = 9182351182260536087L;
    @Schema(description = "试卷编码")
    private String paperCode;
}
