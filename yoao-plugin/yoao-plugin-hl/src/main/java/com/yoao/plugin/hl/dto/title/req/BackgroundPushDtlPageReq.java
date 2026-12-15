package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/8 8:40
 */

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2025-04-08 08:40
 **/
@Schema(description = "后台推送详情列表 请求参数")
@Data
public class BackgroundPushDtlPageReq extends PageRequest {
    private static final long serialVersionUID = -4316778849076921258L;
    @Schema(description = "试卷、问卷编码")
    private String paperOrVoteCode;
}
