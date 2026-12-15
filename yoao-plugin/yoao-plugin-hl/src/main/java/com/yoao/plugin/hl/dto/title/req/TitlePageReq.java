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
 * @create: 2023-12-19 09:35
 **/
@Schema(description = "题目列表请求参数")
@Data
public class TitlePageReq extends PageRequest {
    private static final long serialVersionUID = -4607600386763303679L;
    @Schema(description = "题目编码")
    private String titleCode;

    @Schema(description = "题干名称")
    private String titleStemName;

    @Schema(description = "题型")
    private String titleType;

    @Schema(description = "标签")
    private List<String> tags;

    @Schema(description = "调用次数（起始）")
    private Long callTimesBegin;

    @Schema(description = "调用次数（结束）")
    private Long callTimesEnd;

    @Schema(description = "正确率(起始)")
    private Long accuracyBegin;

    @Schema(description = "正确率(结束)")
    private Long accuracyEnd;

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

    @Schema(description = "已存在的题目编码")
    private List<String> existTitleCodes;

    @Schema(description = "是否手动选题，父：yes_no")
    private String isManualChoiceTitle;

    @Schema(description = "试卷名称")
    private String paperName;

    @Schema(description = "问卷名称")
    private String voteName;

    @Schema(description = "创建人编码")
    private Long createBy;

    @Schema(description = "修改人编码")
    private Long updateBy;

    @Schema(description = "归属分组 父：117811386638208888622115")
    private String belongGroup;
}
