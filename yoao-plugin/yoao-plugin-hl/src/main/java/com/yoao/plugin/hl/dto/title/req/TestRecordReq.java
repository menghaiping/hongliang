package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-22 13:34
 **/
@Schema(description = "测试记录请求参数")
@Data
public class TestRecordReq extends PageRequest {
    private static final long serialVersionUID = -1048090170179854305L;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;
}
