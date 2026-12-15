package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-21 15:47
 **/
@Schema(description = "移动题目请求参数")
@Data
public class MoveTitleReq extends BaseRequest {
    private static final long serialVersionUID = 1918587256187188225L;
    @Schema(description = "排序")
    private Integer sort;
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "题目编码")
    private String titleCode;
}
