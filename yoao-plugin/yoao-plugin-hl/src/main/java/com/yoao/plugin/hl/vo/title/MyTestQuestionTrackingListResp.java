package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/8/29 17:12
 */

import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-08-29 17:12
 **/
@Schema(description = "我的测试（问题跟踪）返回参数")
@Data
public class MyTestQuestionTrackingListResp implements Serializable {
    private static final long serialVersionUID = -6212623356886817448L;
    @Schema(description = "id")
    private Long id;
    @Schema(description = "名称")
    private String questionTrackingName;
    @Schema(description = "code")
    private String questionTrackingCode;
    @Schema(description = "提交时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "关联类型")
    private String relevanceProductType;
    @Schema(description = "关联名称")
    private String relevanceProductName;

}
