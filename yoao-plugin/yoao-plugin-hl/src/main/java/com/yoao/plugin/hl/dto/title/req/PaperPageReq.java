package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-20 14:21
 **/
@Schema(description = "试卷列表请求参数")
@Data
public class PaperPageReq extends PageRequest {
    private static final long serialVersionUID = -1063864589390518544L;
    @Schema(description = "试卷编码")
    private String paperCode;
    @Schema(description = "试卷名称")
    private String paperName;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "标签")
    private List<String> tags;
    @Schema(description = "题目数量(起始)")
    private Integer titleNumBegin;
    @Schema(description = "题目数量(结束)")
    private Integer titleNumEnd;
    @Schema(description = "答题人次(起始)")
    private Integer answerTimesBegin;
    @Schema(description = "答题人次(结束)")
    private Integer answerTimesEnd;
    @Schema(description = "创建时间(起始)", hidden = true)
    private LocalDateTime gmtCreateBegin;
    @Schema(description = "创建时间(起始)")
    private Long gmtCreateBeginLong;
    @Schema(description = "创建时间(结束)", hidden = true)
    private LocalDateTime gmtCreateEnd;
    @Schema(description = "创建时间(结束)")
    private Long gmtCreateEndLong;
    @Schema(description = "修改时间(起始)", hidden = true)
    private LocalDateTime gmtModifiedBegin;
    @Schema(description = "修改时间(起始)")
    private Long gmtModifiedBeginLong;
    @Schema(description = "修改时间(结束)", hidden = true)
    private LocalDateTime gmtModifiedEnd;
    @Schema(description = "修改时间(结束)")
    private Long gmtModifiedEndLong;
    @Schema(description = "已存在编码 试卷、问卷")
    private List<String> excludeCodes;
    @Schema(description = "创建人编码")
    private Long createBy;
    @Schema(description = "修改人编码")
    private Long updateBy;
    @Schema(description = "归属分组 父：117811386638208888622115")
    private String belongGroup;
    @Schema(description = "考试类型,父：117811526947318888575619")
    private String testType;
    @Schema(description = "选题方式，父：117811528032908888024119")
    private String chooseTitleType;

}
