package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/11 9:30
 */

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-09-11 09:30
 **/
@Schema(description = "添加作业列表——试卷 返回参数")
@Data
public class AddTestPaperListResp implements Serializable {
    private static final long serialVersionUID = 5041728192540710953L;

    @Schema(description = "试卷编码")
    private String paperCode;

    @Schema(description = "试卷版本")
    private String paperVersionsCode;

    @Schema(description = "试卷名称")
    private String paperName;

    @Schema(description = "分值")
    private Integer score;

    @Schema(description = "题目数")
    private Integer titleNum;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "创建时间")
    private LocalDateTime gmtCreate;

}
