package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/12/25 17:21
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
 * @create: 2024-12-25 17:21
 **/
@Schema(description = "推荐线下课程信息")
@Data
public class RecommendOfflineCourse {
    @Schema(description = "推荐类型-字典值")
    private String recommendType;

    @Schema(description = "推荐类型名称")
    private String recommendTypeName;

    @Schema(description = "课程编号")
    private String code;

    @Schema(description = "课程名称")
    private String courseName;

    @Schema(description = "主图")
    private String imgMain;

    @Schema(description = "讲师名称，多个逗号分隔")
    private String lecturers;

    @Schema(description = "是否报名以及签到状态,已报名:yes_no_yes,未报名:yes_no_no,签到状态:1202106011104468888364047,1202106011104538888540684")
    private String status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "关联方式")
    private String way;
}
