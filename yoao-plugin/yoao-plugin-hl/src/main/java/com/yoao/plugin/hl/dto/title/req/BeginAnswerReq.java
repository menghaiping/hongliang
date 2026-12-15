package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-27 08:33
 **/
@Schema(description = "开始答题请求参数")
@Data
public class BeginAnswerReq extends BaseRequest {
    private static final long serialVersionUID = -5146448618312991798L;
    @Schema(description = "试卷版本编码")
    private String paperVersionsCode;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;
    @Schema(description = "答题入口编码")
    private String entranceCode;
    @Schema(description = "答题入口来源 父：117241388026158888999898")
    private String entranceSource;
    @Schema(description = "是否预览")
    private String isPreview;

}
