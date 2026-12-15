package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/12/25 8:46
 */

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
 * @create: 2024-12-25 08:46
 **/
@Schema(description = "推荐学习")
@Data
public class RecommendStudyReq {
    @Schema(description = "学习类型")
    private String recommendType;
    @Schema(description = "推荐信息")
    private List<AddRecommendInfo> addRecommendInfoList;

}
