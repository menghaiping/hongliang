package com.yoao.plugin.hl.vo.customer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "客户标签视图")
public class CustomerTagView {

    @Schema(description = "标签code", example = "code")
    private String tagCode;

    @Schema(description = "标签名称", example = "tagName")
    private String tagValue;

}
