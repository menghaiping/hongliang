package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-02 17:54
 **/
@Schema(description = "问题跟踪列表请求参数")
@Data
public class QuestionTrackingPageReq extends PageRequest {
    private static final long serialVersionUID = -4755421020144932905L;
    @Schema(description = "问题跟踪编码")
    private String questionTrackingCode;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "分享人编码")
    private String shareCustomerName;
    @Schema(description = "分享人Id")
    private Long shareCustomerUserId;
    @Schema(description = "状态")
    private String status;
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
    @Schema(description = "关联课期")
    private String relevanceOfflineLessonName;
    @Schema(description = "关联直播")
    private String relevanceLiveSceneName;

}
