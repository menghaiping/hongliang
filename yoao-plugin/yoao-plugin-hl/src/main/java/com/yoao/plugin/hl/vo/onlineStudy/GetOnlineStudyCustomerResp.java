package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 功能描述
 *
 * @author xl
 * @date 2021/5/17 9:56
 */
@Data
@Tag(name="线上学习权益查询线上学习详情")
public class GetOnlineStudyCustomerResp implements Serializable {

    private static final long serialVersionUID = -1622870587755153335L;

    @Schema(description = "线上学习编号")
    private String onlineStudyCode;

    @Schema(description = "线上学习类型")
    private String studyType;

    @Schema(description = "课程价格")
    private Integer unitPrice;

    @Schema(description = "课程所属专栏详情")
    private List<OnlineStudyColumnCustomerDtlResp> columnDtls;



}
