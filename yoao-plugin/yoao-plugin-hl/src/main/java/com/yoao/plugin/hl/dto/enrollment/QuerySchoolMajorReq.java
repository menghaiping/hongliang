package com.yoao.plugin.hl.dto.enrollment;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 招生院校与专业查询请求
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "招生院校与专业查询请求")
public class QuerySchoolMajorReq extends PageRequest {

    @Schema(description = "查询关键词（专业名称或院校名称）")
    private String keyword;
}
