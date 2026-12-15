package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-03-04 10:04
 **/
@Schema(description = "批量删除问卷请求参数")
@Data
public class BatchDeleteVote extends BaseRequest {
    private static final long serialVersionUID = 7953233150586724871L;
    @Schema(description = "问卷编码")
    private List<String> voteCodes;
}
