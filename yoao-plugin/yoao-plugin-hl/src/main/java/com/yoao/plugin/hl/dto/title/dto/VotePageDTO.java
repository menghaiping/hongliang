package com.yoao.plugin.hl.dto.title.dto;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-24 15:26
 **/
@Schema(description = "问卷列表返回参数")
@Data
public class VotePageDTO extends PageRequest {
    private static final long serialVersionUID = 4114405011681898123L;
    @Schema(description = "问卷编码")
    private String voteCode;

    @Schema(description = "问卷版本编码")
    private String voteVersionsCode;

    @Schema(description = "问卷名称")
    private String voteName;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "开始时间")
    private LocalDateTime startingTime;

    @Schema(description = "截止时间")
    private LocalDateTime deadline;

    @Schema(description = "参与人数")
    private Integer answerNum;

    @Schema(description = "创建时间")
    private LocalDateTime gmtCreate;

    @Schema(description = "修改时间")
    private LocalDateTime gmtModified;
}
