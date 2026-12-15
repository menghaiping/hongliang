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
 * @create: 2024-01-24 15:13
 **/
@Schema(description = "问卷列表请求参数")
@Data
public class VotePageReq extends PageRequest {
    private static final long serialVersionUID = -7431594616771016714L;
    @Schema(description = "问卷编码")
    private String voteCode;
    @Schema(description = "问卷名称")
    private String voteName;
    @Schema(description = "状态")
    private String status;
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
    @Schema(description = "创建时间--起始", hidden = true)
    private LocalDateTime gmtCreateBegin;
    @Schema(description = "创建时间--起始")
    private Long gmtCreateBeginLong;
    @Schema(description = "创建时间--结束", hidden = true)
    private LocalDateTime gmtCreateEnd;
    @Schema(description = "创建时间--结束")
    private Long gmtCreateEndLong;
    @Schema(description = "已存在编码 试卷、问卷")
    private List<String> excludeCodes;
}
