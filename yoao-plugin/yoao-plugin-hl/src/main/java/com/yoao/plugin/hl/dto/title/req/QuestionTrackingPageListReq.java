package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/8/28 17:13
 */

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-08-28 17:13
 **/
@Schema(description = "学员问题跟踪列请求参数")
@Data
public class QuestionTrackingPageListReq extends PageRequest {
    private static final long serialVersionUID = 6851538883343539396L;
    @Schema(description = "客户名称")
    private String customerName;
    @Schema(description = "展示类型：1我的客户 2我邀请的")
    private String showType;
}
