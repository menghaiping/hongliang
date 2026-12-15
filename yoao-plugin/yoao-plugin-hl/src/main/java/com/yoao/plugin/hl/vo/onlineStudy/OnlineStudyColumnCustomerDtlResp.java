package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;

/**
 * 功能描述
 *
 * @author xl
 * @date 2021/5/17 10:07
 */
@Data
@Tag(name="线上学习权益查询线上学习详情--所属专栏详情")
public class OnlineStudyColumnCustomerDtlResp implements Serializable {

    private static final long serialVersionUID = -1622870587755153335L;

    @Schema(description = "专栏编号")
    private String columnCode;

    @Schema(description = "更新集数")
    private Integer publishChapterNum;
}
