package com.yoao.plugin.hl.dto.title.dto;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/10/18 13:54
 */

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
 * @create: 2024-10-18 13:54
 **/
@Schema(description = "我的测试（问题跟踪）返回参数")
@Data
public class MyTestQuestionTrackingListDTO implements Serializable {
    private static final long serialVersionUID = 425389596311409047L;

    @Schema(description = "id")
    private Long id;
    @Schema(description = "code")
    private String questionTrackingCode;
    @Schema(description = "提交时间")
    private LocalDateTime submitTime;
    @Schema(description = "关联产品编码")
    private String relevanceProductCode;
    @Schema(description = "关联产品类型 字典值")
    private String productType;
}
