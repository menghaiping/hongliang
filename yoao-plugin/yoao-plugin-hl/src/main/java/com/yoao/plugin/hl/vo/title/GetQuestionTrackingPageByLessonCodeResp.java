package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/11/29 15:04
 */

import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-11-29 15:04
 **/
@Schema(description = "根据入口编码查问题跟踪 返回参数")
@Data
public class GetQuestionTrackingPageByLessonCodeResp implements Serializable {
    private static final long serialVersionUID = -6991907684394757211L;
    @Schema(description = "客户姓名")
    private String customerName;

    @Schema(description = "跟踪问题")
    private List<QuestionTrackingDtl> questionNameList;

    @Schema(description = "提交时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
}
