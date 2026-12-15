package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-21 14:35
 **/
@Schema(description = "选择题目---手动选题 请求参数")
@Data
public class ManualChoiceTitleReq extends BaseRequest {
    private static final long serialVersionUID = -5816085229202767080L;
    @Schema(description = "题目编码")
    private List<ChoiceTitleReq> choiceTitleReqList;
}
