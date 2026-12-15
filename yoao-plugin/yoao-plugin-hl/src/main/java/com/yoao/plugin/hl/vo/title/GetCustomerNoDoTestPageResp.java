package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/11/27 8:44
 */

import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-11-27 08:44
 **/
@Schema(description = "获取登录人未答作业列表返回参数")
@Data
public class GetCustomerNoDoTestPageResp implements Serializable {
    private static final long serialVersionUID = -7895286047966521036L;
    @Schema(description = "课期编码")
    private String lessonCode;
    @Schema(description = "课期名称")
    private String lessonName;
    @Schema(description = "开课日期")
    @DateTimeFormat
    private LocalDateTime lessonStartDate;
    @Schema(description = "结课日期")
    @DateTimeFormat
    private LocalDateTime lessonEndDate;
    @Schema(description = "作业数")
    private Integer testNum;
    @Schema(description = "已推送的试卷、问卷版本编码")
    private List<String> pushVersionsCodes;
}
