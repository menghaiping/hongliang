package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/11/11 17:45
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
 * @create: 2024-11-11 17:45
 **/
@Schema(description = "个人排行请求参数")
@Data
public class PersonalRankingListReq extends PageRequest {
    private static final long serialVersionUID = -6713086797077090346L;
    @Schema(description = "课期编码")
    private String offlineLessonCode;
    @Schema(description = "版本编码")
    private String versionsCode;
}
