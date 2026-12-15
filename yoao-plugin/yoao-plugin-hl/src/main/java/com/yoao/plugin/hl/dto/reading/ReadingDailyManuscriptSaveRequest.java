package com.yoao.plugin.hl.dto.reading;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "能量朗读每日一读稿件保存请求")
public class ReadingDailyManuscriptSaveRequest extends BaseRequest {


    @Schema(description = "关联稿件code")
    private String manuscriptCode;

    @Schema(description = "排序")
    private Integer sort;

}
