package com.yoao.plugin.hl.vo.customer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "学员列表视图")
public class CustomerCountView {

    @Schema(description = "总课时数")
    private Long totalClassNum;

    @Schema(description = "已使用数量")
    private Long usedClassNum;

    @Schema(description = "课程类型")
    private String courseType;

    @Schema(description = "课程类型名称")
    private String courseTypeName;

}
