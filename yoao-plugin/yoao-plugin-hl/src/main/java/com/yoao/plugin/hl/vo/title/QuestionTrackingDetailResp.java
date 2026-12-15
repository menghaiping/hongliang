package com.yoao.plugin.hl.vo.title;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.yoao.plugin.hl.dto.title.req.QuestionInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-02 14:43
 **/
@Schema(description = "问题详情返回参数")
@Data
public class QuestionTrackingDetailResp implements Serializable {
    private static final long serialVersionUID = -931243745201941360L;
    @Schema(description = "名称")
    private String questionTrackingName;
    @Schema(description = "提交时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "进度")
    private String schedule;
    @Schema(description = "问题信息")
    private List<QuestionInfo> questionInfos;
}
