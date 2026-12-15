package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-21 16:39
 **/
@Schema(description = "修改试卷状态请求参数")
@Data
public class UpdatePaperStatusReq extends BaseRequest {
    private static final long serialVersionUID = -3329345725231588674L;
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "试卷状态")
    private String status;
}
