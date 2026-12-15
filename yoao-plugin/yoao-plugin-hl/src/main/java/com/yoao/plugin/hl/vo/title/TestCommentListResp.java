package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/12/26 13:27
 */

import com.alibaba.excel.annotation.format.DateTimeFormat;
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
 * @create: 2024-12-26 13:27
 **/
@Schema(description = "作业点名列表返回参数")
@Data
public class TestCommentListResp implements Serializable {
    private static final long serialVersionUID = -3782247279323487225L;
    @Schema(description = "线下课期code")
    private String lessonCode;
    @Schema(description = "线下课期Name")
    private String lessonName;
    @Schema(description = "开课日期")
    @DateTimeFormat
    private LocalDateTime lessonStartDate;
    @Schema(description = "结课日期")
    @DateTimeFormat
    private LocalDateTime lessonEndDate;
    @Schema(description = "作业数量")
    private Integer testNum;
    @Schema(description = "1.桌长 2.助教 3班长团组织身份 4课期讲师")
    private Integer type;
}
