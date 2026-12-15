package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/10/17 14:26
 */

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-10-17 14:26
 **/
@Schema(description = "课中作业题目统计（试卷、问卷） 请求参数")
@Data
public class TestPaperTitleStatisticsReq extends BaseRequest {
    private static final long serialVersionUID = -1005709840821402129L;
    @Schema(description = "版本编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String versionsCode;
    @Schema(description = "课期编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String offlineLessonCode;
}
