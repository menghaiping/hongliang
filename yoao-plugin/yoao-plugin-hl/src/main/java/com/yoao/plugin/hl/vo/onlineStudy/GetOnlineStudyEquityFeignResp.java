package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;

/**
 * 功能描述
 *
 * @author xl
 * @date 2021/3/31 11:31
 */
@Data
@Tag(name="获取线上课程权益返回参数")
public class GetOnlineStudyEquityFeignResp implements Serializable {

    private static final long serialVersionUID = 3570306557713951491L;

    @Schema(description = "线上学习编号")
    private String onlineStudyCode;

    @Schema(description = "是否有权限,父code:1596682955895228010358")
    private String isAuthority;

    @Schema(description = "线上课程权限来源类型")
    private String authoritySource;

}
