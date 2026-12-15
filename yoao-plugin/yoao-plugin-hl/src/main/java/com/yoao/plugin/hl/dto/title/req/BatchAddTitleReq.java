package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-25 16:36
 **/
@Schema(description = "批量添加请求参数")
@Data
public class BatchAddTitleReq extends BaseRequest {
    private static final long serialVersionUID = -567997895608116552L;
    @Schema(description = "添加请求参数")
    private List<AddTitleReq> addTitleReqList;
}
