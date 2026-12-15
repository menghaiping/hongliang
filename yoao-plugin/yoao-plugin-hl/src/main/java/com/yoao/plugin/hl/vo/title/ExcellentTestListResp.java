package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/24 11:09
 */

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-04-24 11:09
 **/
@Schema(description = "优秀作业列表返回参数")
@Data
public class ExcellentTestListResp implements Serializable {
    private static final long serialVersionUID = 7668776249743697414L;
    @Schema(description = "优秀作业数")
    private Integer excellentNum = 0;
    @Schema(description = "评论作业数")
    private Integer commentTestNum = 0;
    @Schema(description = "优秀作业详情")
    private List<ExcellentTestDtl> excellentTestDtlList;
}
