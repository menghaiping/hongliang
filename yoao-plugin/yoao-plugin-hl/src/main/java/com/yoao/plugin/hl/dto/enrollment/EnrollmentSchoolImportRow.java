package com.yoao.plugin.hl.dto.enrollment;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.yoao.boot.excel.annotation.ExcelSelected;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 招生院校导入模板行
 * </p>
 * 字段顺序即模板列顺序；年度由页面上选择后注入，模板里不出现这一列，
 * 免得用户把 2027 的数据填进 2026 的行。
 *
 * @author system
 * @since 2026-11-03
 */
@Data
@Schema(description = "招生院校导入模板行")
public class EnrollmentSchoolImportRow {

    @ExcelProperty("院校代码")
    @Schema(description = "院校代码，与年度一起构成业务唯一键")
    private String schoolCode;

    @ExcelProperty("院校名称")
    @Schema(description = "院校名称")
    private String schoolName;

    @ExcelProperty("院校类别")
    @ExcelSelected(source = {"公办", "民办"})
    @Schema(description = "院校类别：公办/民办")
    private String schoolType;

    @ExcelProperty("所在地")
    @Schema(description = "所在地，如「郑州」")
    private String location;

    @ExcelProperty("招生网站")
    @Schema(description = "招生网站，https:// 开头")
    private String website;

    /**
     * 导入目标年度，页面上选，不从 Excel 读
     */
    @ExcelIgnore
    @Schema(description = "年度（页面选择注入）")
    private Integer year;
}
