package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/12/26 17:54
 */

import com.yoao.boot.common.PageRequest;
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
 * @create: 2024-12-26 17:54
 **/
@Schema(description = "学员作业点评请求参数")
@Data
public class CustomerTestRecommendListReq extends PageRequest {
    private static final long serialVersionUID = -4341447910874221048L;
    @Schema(description = "登陆人编码", hidden = true)
    private String customerCode;
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "试卷版本编码")
    private String paperVersionsCode;
    @Schema(description = "课期编码")
    private String lessonCode;
    @Schema(description = "答题客户编码")
    private List<String> answerCustomerCodes;
    @Schema(description = "点评类型   1已点评  2未点评")
    private String commentType;
}
