package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-22 11:25
 **/
@Schema(description = "删除答题成绩请求参数")
@Data
public class DeleteAnswerGrade extends BaseRequest {
    private static final long serialVersionUID = 7485461035025195722L;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
}
