package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/9/26 14:09
 */

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2025-09-26 14:09
 **/
@Schema(description = "获取客气下所有已推送的试卷、问卷返回参数")
@Data
public class PushTestByLessonCodeListResp implements Serializable {
    @Schema(description = "课期编码")
    private String lessonCode;
    @Schema(description = "版本编码")
    private String versionsCode;
}
