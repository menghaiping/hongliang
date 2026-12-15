package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/24 11:07
 */

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-04-24 11:07
 **/
@Schema(description = "优秀作业列表请求参数")
@Data
public class ExcellentTestListReq extends PageRequest {
    private static final long serialVersionUID = -761878884061399310L;
    @Schema(description = "课期编码")
    private String offlineLessonCode;
    @Schema(description = "试卷或问卷版本编码")
    private String versionsCode;
}
