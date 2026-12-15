package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/11 10:29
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
 * @create: 2024-09-11 10:29
 **/
@Schema(description = "添加作业列表——问卷 请求参数")
@Data
public class AddTestVoteListReq extends PageRequest {
    private static final long serialVersionUID = 6387505344842724900L;
    @Schema(description = "问卷名称")
    private String voteName;
}
