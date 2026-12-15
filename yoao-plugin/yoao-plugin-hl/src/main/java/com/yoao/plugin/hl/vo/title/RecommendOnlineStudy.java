package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/12/25 13:31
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
 * @create: 2024-12-25 13:31
 **/
@Schema(description = "推荐线上课程")
@Data
public class RecommendOnlineStudy {
    @Schema(description = "推荐类型-字典值")
    private String recommendType;
    @Schema(description = "推荐类型名称")
    private String recommendTypeName;
    @Schema(description = "图片")
    private String img;
    @Schema(description = "产品名称")
    private String productName;
    @Schema(description = "观看进度")
    private String schedule;
    @Schema(description = "讲师")
    private String lecturerName;
    @Schema(description = "是否看过")
    private String isSee;
    @Schema(description = "排序")
    private Integer sort;
    @Schema(description = "线上课程编码")
    private String onlineStudyCode;
    @Schema(description = "类型")
    private String studyType;
    @Schema(description = "关联方式")
    private String way;
    @Schema(description = "是否完成 专栏：全部看完；音视频：进度100.00%;图文：看过")
    private String isFinish;
}
