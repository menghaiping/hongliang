package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 线上课程操作记录请求参数（兼容 zhenghe-bmp 的 OnlineStudyOperatingRecordReq）
 *
 * @author tdd
 */
@Getter
@Setter
@ToString
@Tag(name = "线上课程操作记录请求参数")
public class OnlineStudyOperatingRecordReq extends PageRequest {

    private static final long serialVersionUID = 1L;

    @Schema(description = "线上课程编码", required = true)
    private String onlineStudyCode;
}
