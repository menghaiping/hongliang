package com.yoao.plugin.hl.dto.title.dto;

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
 * @create: 2024-12-27 10:42
 **/
@Schema(description = "推荐学习详情返回参数")
@Data
public class RecommendStudyDTO implements Serializable {
    private static final long serialVersionUID = -2794982901045095710L;

    @Schema(description = "试卷编码")
    private String paperCode;

    @Schema(description = "试卷、题干名称")
    private String name;

    @Schema(description = "试卷版本号")
    private String paperVersionsCode;

    @Schema(description = "推荐类型")
    private String recommendType;

    @Schema(description = "推荐编码")
    private String recommendCode;

    @Schema(description = "推荐子类型")
    private String recommendSubType;

    @Schema(description = "推荐名称")
    private String recommendName;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "方式")
    private String way;

}
