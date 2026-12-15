package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/11/19 14:53
 */

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-11-19 14:53
 **/
@Schema(description = "排行榜题头请求参数")
@Data
public class RankingTabReq extends BaseRequest {
    private static final long serialVersionUID = -3399083120509590899L;
    @Schema(description = "课期编码")
    private String offlineLessonCode;
    @Schema(description = "版本编码")
    private String versionsCode;
}
