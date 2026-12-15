package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-21 16:13
 **/
@Schema(description = "选择题目---删除题目请求参数")
@Data
public class DeleteChoiceTitleReq extends BaseRequest {
    private static final long serialVersionUID = -248315442172003811L;
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "题目编码")
    private String titleCode;
}
