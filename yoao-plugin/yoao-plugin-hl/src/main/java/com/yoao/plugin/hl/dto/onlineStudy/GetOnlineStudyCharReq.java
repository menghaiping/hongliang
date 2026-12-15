package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 获取线上课程学习数据计数图表数据 - 请求参数
 */
@Data
public class GetOnlineStudyCharReq extends BaseRequest {

    private static final long serialVersionUID = 1L;

    @Schema(description = "专栏code")
    private String code;

    @Schema(description = "1、按周，2、按月")
    private Integer type;
}
