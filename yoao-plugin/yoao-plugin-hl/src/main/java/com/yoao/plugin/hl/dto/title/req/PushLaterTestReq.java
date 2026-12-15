package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/10/18 21:12
 */

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-10-18 21:12
 **/
@Schema(description = "推送后的课中作业 请求参数")
@Data
public class PushLaterTestReq extends BaseRequest {
    private static final long serialVersionUID = 5318818564711385556L;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;
    @Schema(description = "课期编码")
    private String offlineLessonCode;
    @Schema(description = "已推送的试卷、问卷版本编码")
    private List<String> pushVersionsCodes;

}
