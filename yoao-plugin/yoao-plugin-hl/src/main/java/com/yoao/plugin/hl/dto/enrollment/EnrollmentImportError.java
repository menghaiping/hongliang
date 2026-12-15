package com.yoao.plugin.hl.dto.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <p>
 * 数据中心 Excel 导入的单条校验错误
 * </p>
 * 行号与 Excel 里看到的行号一致（表头算第 1 行），便于用户直接定位。
 *
 * @author system
 * @since 2026-11-03
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Excel 导入错误明细")
public class EnrollmentImportError {

    @Schema(description = "Excel 行号（表头为第 1 行）")
    private Integer rowNo;

    @Schema(description = "出错列名")
    private String column;

    @Schema(description = "错误原因")
    private String message;
}
