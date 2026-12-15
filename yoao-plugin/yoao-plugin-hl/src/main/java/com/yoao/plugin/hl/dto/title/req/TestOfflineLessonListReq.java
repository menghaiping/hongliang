package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/11 16:26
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
 * @create: 2024-09-11 16:26
 **/
@Schema(description = "课中作业列表请求参数")
@Data
public class TestOfflineLessonListReq extends PageRequest {
    private static final long serialVersionUID = 6338567661264288692L;
    @Schema(description = "开课前、开课中、已结课  父：117260385631098888426712", requiredMode = Schema.RequiredMode.REQUIRED)
    private String timeType;
}
