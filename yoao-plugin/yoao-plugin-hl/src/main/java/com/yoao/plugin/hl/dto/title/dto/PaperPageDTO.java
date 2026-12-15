package com.yoao.plugin.hl.dto.title.dto;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-20 14:26
 **/
@Schema(description = "试卷列表返回参数")
@Data
public class PaperPageDTO extends PageRequest {
    private static final long serialVersionUID = -643025295603148028L;
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "试卷名称")
    private String paperName;
    @Schema(description = "题目数量")
    private Integer titleNum;
    @Schema(description = "分值")
    private Integer score;
    @Schema(description = "标签")
    private String tagCode;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "答题人次")
    private Integer answerTimes;
    @Schema(description = "创建时间")
    private LocalDateTime gmtCreate;
    @Schema(description = "修改时间")
    private LocalDateTime gmtModified;
    @Schema(description = "试卷版本号")
    private String paperVersionsCode;
    @Schema(description = "标签")
    private String tagNames;
    @Schema(description = "创建人编码")
    private Long createBy;
    @Schema(description = "修改人编码")
    private Long updateBy;
    @Schema(description = "归属分组")
    private String belongGroup;
    @Schema(description = "考试类型")
    private String testType;
    @Schema(description = "选题方式")
    private String chooseTitleType;
    @Schema(description = "选题数量")
    private Integer chooseTitleNum;
}
