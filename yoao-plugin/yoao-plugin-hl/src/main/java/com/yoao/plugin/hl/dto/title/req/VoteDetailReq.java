package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-24 17:01
 **/
@Schema(description = "查看问卷请求参数")
@Data
public class VoteDetailReq extends BaseRequest {
    private static final long serialVersionUID = -8890949662813973397L;
    @Schema(description = "问卷编码")
    private String voteCode;
    @Schema(description = "问卷版本")
    private String voteVersionsCode;
}
