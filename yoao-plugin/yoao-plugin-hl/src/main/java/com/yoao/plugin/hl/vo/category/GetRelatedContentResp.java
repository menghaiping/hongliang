package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <p>
 * 关联内容下拉框
 * </p>
 *
 * @author myk
 * @since 2020-12-10
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "关联内容下拉框返回值")
public class GetRelatedContentResp {
    @Schema(description = "code")
    private String code;

    @Schema(description = "name")
    private String name;

}
