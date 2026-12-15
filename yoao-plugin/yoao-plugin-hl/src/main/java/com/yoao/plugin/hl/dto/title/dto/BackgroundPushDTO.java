package com.yoao.plugin.hl.dto.title.dto;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/9 9:20
 */

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-04-09 09:20
 **/
@Schema(description = "获取试卷问卷信息 返回参数")
@Data
public class BackgroundPushDTO implements Serializable {
    private static final long serialVersionUID = -538471070112685254L;
    @Schema(description = "试卷，问卷名称")
    private String paperOrVoteName;
}
