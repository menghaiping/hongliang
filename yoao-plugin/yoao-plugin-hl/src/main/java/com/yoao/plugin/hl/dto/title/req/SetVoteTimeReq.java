package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/8/19 12:38
 */

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-08-19 12:38
 **/
@Schema(description = "编辑问卷时间请求参数")
@Data
public class SetVoteTimeReq extends BaseRequest {
    private static final long serialVersionUID = -44835036135635499L;
    @Schema(description = "起始时间")
    private Long startingTimeLong;

    @Schema(description = "截止时间")
    private Long deadlineLong;

    @Schema(description = "问卷编码")
    private String voteCode;

    @Schema(description = "问卷版本编码")
    private String voteVersionsCode;
}
