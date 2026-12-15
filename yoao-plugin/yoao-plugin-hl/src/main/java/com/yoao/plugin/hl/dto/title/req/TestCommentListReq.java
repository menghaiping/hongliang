package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/12/26 13:30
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
 * @create: 2024-12-26 13:30
 **/
@Schema(description = "作业点评列表请求参数")
@Data
public class TestCommentListReq extends PageRequest {
    private static final long serialVersionUID = -462394147402082511L;
    @Schema(description = "类型")
    private String type;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;
    @Schema(description = "课期名称")
    private String lessonName;
}
