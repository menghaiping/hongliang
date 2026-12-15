package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/11 9:31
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
 * @create: 2024-09-11 09:31
 **/
@Schema(description = "添加作业列表——试卷  请求参数")
@Data
public class AddTestPaperListReq extends PageRequest {
    private static final long serialVersionUID = -2556194033864462033L;
    @Schema(description = "试卷名称")
    private String paperName;
}
