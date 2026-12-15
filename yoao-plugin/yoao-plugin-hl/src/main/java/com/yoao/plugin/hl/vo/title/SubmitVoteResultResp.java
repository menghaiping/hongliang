package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-24 17:56
 **/
@Schema(description = "提交投票结果返回参数")
@Data
public class SubmitVoteResultResp implements Serializable {
    private static final long serialVersionUID = 2013024798370734311L;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
}
