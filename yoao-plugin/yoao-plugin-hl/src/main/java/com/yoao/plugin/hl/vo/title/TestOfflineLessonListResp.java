package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/11 16:26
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
 * @create: 2024-09-11 16:26
 **/
@Schema(description = "课中作业列表返回参数")
@Data
public class TestOfflineLessonListResp implements Serializable {
    private static final long serialVersionUID = -4094802916568646383L;
    @Schema(description = "课期编码")
    private String lessonCode;
    @Schema(description = "课期名称")
    private String lessonName;
    @Schema(description = "开课日期")
    private LocalDateTime lessonStartDate;
    @Schema(description = "结课日期")
    private LocalDateTime lessonEndDate;
    @Schema(description = "开课前、开课中、已结课  父：117260385631098888426712")
    private String timeType;
    @Schema(description = "作业数")
    private Integer testNum;
}
