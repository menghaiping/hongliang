package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/13 14:00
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
 * @create: 2024-09-13 14:00
 **/
@Schema(description = "添加作业列表 请求参数")
@Data
public class AddTestListReq extends BaseRequest {
    private static final long serialVersionUID = -5925394832190140048L;
    @Schema(description = "课期编码")
    private String offlineLessonCode;
    @Schema(description = "作业信息")
    private List<TestPaperAndVoteInfo> testPaperAndVoteInfos;
}
