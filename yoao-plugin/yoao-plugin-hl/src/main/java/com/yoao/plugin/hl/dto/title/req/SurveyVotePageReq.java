package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * @author tdd
 * @data 2026/5/14 17:45
 */
@Schema(description = "调研问卷列表请求参数")
@Data
public class SurveyVotePageReq extends PageRequest {
    private static final long serialVersionUID = -8354795485832591998L;
    @Schema(description = "问卷编码")
    private String surveyVoteCode;
    @Schema(description = "问卷名称")
    private String voteName;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "题目数量--起始")
    private Integer titleNumBegin;
    @Schema(description = "题目数量--结束")
    private Integer titleNumEnd;
    @Schema(description = "修改时间--起始", hidden = true)
    private LocalDateTime gmtModifiedBegin;
    @Schema(description = "修改时间--起始")
    private Long gmtModifiedBeginLong;
    @Schema(description = "修改时间--结束", hidden = true)
    private LocalDateTime gmtModifiedEnd;
    @Schema(description = "修改时间--结束")
    private Long gmtModifiedEndLong;
    @Schema(description = "参与人数--起始")
    private Integer answerNumBegin;
    @Schema(description = "参与人数--结束")
    private Integer answerNumEnd;
    @Schema(description = "参与人次--起始")
    private Integer participationCountBegin;
    @Schema(description = "参与人次--结束")
    private Integer participationCountEnd;
    @Schema(description = "创建时间--起始", hidden = true)
    private LocalDateTime gmtCreateBegin;
    @Schema(description = "创建时间--起始")
    private Long gmtCreateBeginLong;
    @Schema(description = "创建时间--结束", hidden = true)
    private LocalDateTime gmtCreateEnd;
    @Schema(description = "创建时间--结束")
    private Long gmtCreateEndLong;
    @Schema(description = "已存在编码 调研问卷编码")
    private List<String> excludeCodes;
}
