package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-24 17:28
 **/
@Schema(description = "开始投票请求参数")
@Data
public class BeginVoteReq extends BaseRequest {
    private static final long serialVersionUID = 2549798630682823334L;
    @Schema(description = "问卷版本编码")
    private String voteVersionsCode;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;
    @Schema(description = "答题入口编码")
    private String entranceCode;
    @Schema(description = "答题入口来源 父：117241388026158888999898")
    private String entranceSource;
}
