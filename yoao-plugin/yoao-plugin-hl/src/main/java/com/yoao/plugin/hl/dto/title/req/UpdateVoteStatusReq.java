package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-03-22 08:56
 **/
@Schema(description = "修改问卷状态请求参数")
@Data
public class UpdateVoteStatusReq extends BaseRequest {
    private static final long serialVersionUID = -6120884643224177372L;
    @Schema(description = "问卷编码")
    private String voteCode;
    @Schema(description = "状态")
    private String status;
}
