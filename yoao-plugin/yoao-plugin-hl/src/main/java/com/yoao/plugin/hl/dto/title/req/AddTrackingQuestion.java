package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/10/17 15:47
 */

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-10-17 15:47
 **/
@Schema(description = "新建问题请求参数")
@Data
public class AddTrackingQuestion {
    @Schema(description = "问题名称")
    private String questionName;
    @Schema(description = "排序")
    private Integer sort;
    @Schema(description = "问题追踪详情编码，用于修改")
    private String questionTrackingDtlCode;
}
