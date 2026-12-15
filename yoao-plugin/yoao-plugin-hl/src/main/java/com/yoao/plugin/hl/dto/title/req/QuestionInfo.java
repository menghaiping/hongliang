package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-02 10:23
 **/
@Schema(description = "新建问题请求参数")
@Data
public class QuestionInfo {
    @Schema(description = "问题名称")
    private String questionName;
    @Schema(description = "排序")
    private Integer sort;
    @Schema(description = "标记时间")
    private LocalDateTime flagTime;
    @Schema(description = "标记人code")
    private String flagCustomerCode;
    @Schema(description = "标记人id")
    private Long flagCustomerUserId;
    @Schema(description = "标记人名称")
    private String flagCustomerName;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "备注")
    private String remark;
}
