package com.yoao.plugin.hl.vo.title;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-20 14:17
 **/
@Schema(description = "试卷列表返回参数")
@Data
public class PaperPageResp implements Serializable {
    private static final long serialVersionUID = 5105484196903470681L;
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "试卷名称")
    private String paperName;
    @Schema(description = "题目数量")
    private String titleNum;
    @Schema(description = "分值")
    private String score;
    @Schema(description = "标签")
    private List<String> tagNames;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "答题人次")
    private Integer answerTimes;
    @Schema(description = "创建时间")
    @DateTimeFormat
    private LocalDateTime gmtCreate;
    @Schema(description = "修改时间")
    @DateTimeFormat
    private LocalDateTime gmtModified;
    @Schema(description = "试卷版本号")
    private String paperVersionsCode;
    @Schema(description = "创建人编码")
    private String createBy;
    @Schema(description = "修改人编码")
    private String updateBy;
    @Schema(description = "归属分组")
    private String belongGroup;
    @Schema(description = "考试类型")
    private String testType;
    @Schema(description = "选题方式")
    private String chooseTitleType;
}
