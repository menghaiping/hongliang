package com.yoao.plugin.hl.dto.reading;

import com.yoao.boot.common.IdRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @ClassName ReadingManuscriptUpdateStatusRequest
 * @Author CYS
 * @Date 2026/7/21 13:05
 * @Description
 **/

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "朗读稿件状态更新请求")
public class ReadingManuscriptUpdateStatusRequest extends IdRequest {

    @Schema(description = "状态，父code：common_status")
    private String status;
}
