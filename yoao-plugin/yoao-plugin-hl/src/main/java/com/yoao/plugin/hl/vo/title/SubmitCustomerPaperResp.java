package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-03 08:55
 **/
@Schema(description = "提交客户试卷返回参数")
@Data
public class SubmitCustomerPaperResp implements Serializable {
    private static final long serialVersionUID = -6372737749124217119L;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;

}
