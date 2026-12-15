package com.yoao.plugin.hl.dto.title.dto;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/11 9:42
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
 * @create: 2024-09-11 09:42
 **/
@Schema(description = "添加作业——试卷 返回参数")
@Data
public class AddTestPaperListDTO implements Serializable{
    private static final long serialVersionUID = 4226782244005159237L;

    @Schema(description = "试卷编码")
    private String paperCode;

    @Schema(description = "试卷版本编码")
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
