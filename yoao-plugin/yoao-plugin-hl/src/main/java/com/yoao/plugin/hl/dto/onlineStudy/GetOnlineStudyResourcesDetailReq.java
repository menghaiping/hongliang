package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author cc
 * @description:
 * @date 2026/9/16 14:23
 */
@Getter
@Setter
@ToString
@Tag(name = "获取线上课程课程资源详情")
public class GetOnlineStudyResourcesDetailReq extends BaseRequest {
    private static final long serialVersionUID = 6097931780641145753L;

    @Schema(description = "课程code", required = true)
    private String code;

    @Schema(description = "课程类型  父：116000632470668888732883  ", required = true)
    private String studyType;
}
