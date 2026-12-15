package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/12/25 10:48
 */

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-12-25 10:48
 **/
@Schema(description = "推荐学习详情返回参数")
@Data
public class RecommendStudyDtlResp implements Serializable {
    private static final long serialVersionUID = 2964906749469389505L;
    @Schema(description = "推荐线上课程")
    private List<RecommendOnlineStudy> recommendOnlineStudyList;
    @Schema(description = "推荐线下课程")
    private RecommendOfflineCourse recommendOfflineCourse;
    @Schema(description = "推荐商品")
    private List<RecommendProduct> recommendProductList;
    @Schema(description = "推荐见证")
    private List<RecommendWitness> recommendWitnessList;
    @Schema(description = "试卷、题干名称")
    private String name;

}
