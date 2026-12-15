package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-25 13:29
 **/
@Schema(description = "投票记录请求参数")
@Data
public class VoteRecordReq extends PageRequest {
    private static final long serialVersionUID = 1570709994678509071L;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;
}
