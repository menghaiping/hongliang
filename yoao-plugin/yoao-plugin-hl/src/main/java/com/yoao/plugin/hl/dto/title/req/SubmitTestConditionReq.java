package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/10/15 16:14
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
 * @create: 2024-10-15 16:14
 **/
@Schema(description = "提交作业情况请求参数")
@Data
public class SubmitTestConditionReq extends BaseRequest {
    private static final long serialVersionUID = -662154631189734485L;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;
    @Schema(description = "试卷或问卷编码")
    private String paperOrVoteCode;
    @Schema(description = "课期编码")
    private String offlineLessonCode;
}
