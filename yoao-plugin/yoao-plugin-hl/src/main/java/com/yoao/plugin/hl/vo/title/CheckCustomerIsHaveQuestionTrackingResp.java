package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/11/5 16:18
 */

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-11-05 16:18
 **/
@Schema(description = "校验客户是否拥有问题跟踪请求参数")
@Data
public class CheckCustomerIsHaveQuestionTrackingResp implements Serializable {
    private static final long serialVersionUID = -3051145902206397933L;
    @Schema(description = "是否拥有问题跟踪")
    private String isHaveQuestionTracking;
    @Schema(description = "问题跟踪编码")
    private String questionTrackingCode;
}
