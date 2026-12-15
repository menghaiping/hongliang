package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-03-21 17:41
 **/
@Schema(description = "复制投票请求参数")
@Data
public class CopyVoteReq extends BaseRequest {
    private static final long serialVersionUID = -1357468182311391285L;
    @Schema(description = "问卷编码")
    private String voteCode;
}
