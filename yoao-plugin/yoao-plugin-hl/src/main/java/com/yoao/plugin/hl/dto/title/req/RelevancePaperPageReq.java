package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-20 09:13
 **/
@Schema(description = "关联试卷列表请求参数")
@Data
public class RelevancePaperPageReq extends PageRequest {
    private static final long serialVersionUID = 1177791287726068653L;
    @Schema(description = "试题编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String titleCode;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "是否为最新")
    private String isNewest;

}
