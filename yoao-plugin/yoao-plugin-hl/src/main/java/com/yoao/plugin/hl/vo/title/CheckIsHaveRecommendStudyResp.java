package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/1/16 16:06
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
 * @create: 2025-01-16 16:06
 **/
@Schema(description = "校验是否有推荐学习 返回参数")
@Data
public class CheckIsHaveRecommendStudyResp implements Serializable {
    private static final long serialVersionUID = -3960677101162822129L;
    @Schema(description = "推荐学习主图")
    private List<String> recommendStudyImgMainList;
    @Schema(description = "是否有推荐学习")
    private String isHaveRecommendStudy;
    @Schema(description = "题目版本编码、试卷版本编码")
    private String versionsCode;

}
