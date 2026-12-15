package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/25 15:08
 */

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-09-25 15:08
 **/
@Schema(description = "根据线下课程编码查课中作业 返回参数")
@Data
public class TestDtlByOfflineCodeResp implements Serializable {
    private static final long serialVersionUID = -5199516083077993028L;
    @Schema(description = "归属模板 字典值")
    private String belongModule;
    @Schema(description = "归属模板")
    private String belongModuleName;
    @Schema(description = "试卷名称")
    private String paperName;
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "题目数量")
    private Integer titleNum;
    @Schema(description = "分值")
    private String score;
    @Schema(description = "创建时间")
    private LocalDateTime gmtCreate;
    @Schema(description = "排序")
    private Integer sort;
    @Schema(description = "关联编码 唯一编码 如：版本号")
    private String relevanceCode;
    @Schema(description = "选题方式")
    private String chooseTitleType;
}
