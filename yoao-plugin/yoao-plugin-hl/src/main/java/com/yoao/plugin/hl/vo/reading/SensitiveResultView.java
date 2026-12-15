package com.yoao.plugin.hl.vo.reading;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName SensitiveResultView
 * @Author CYS
 * @Date 2026/9/4 9:43
 * @Description
 **/

@Data
@NoArgsConstructor
@Schema(description = "敏感词检测结果")
public class SensitiveResultView {

    @Schema(description = "是否存在敏感词")
    private Boolean sensitive;

    @Schema(description = "敏感词说明")
    private String reason;

    public SensitiveResultView(Boolean sensitive, String reason) {
        this.sensitive = sensitive;
        this.reason = reason;
    }

}
