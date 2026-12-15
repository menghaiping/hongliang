package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-19 17:28
 **/
@Schema(description = "批量删除试题请求参数")
@Data
public class BatchDeleteTitleReq extends BaseRequest {
    private static final long serialVersionUID = 2213720334344931811L;
    @Schema(description = "题目编码")
    private List<String>  titleCode;
}
