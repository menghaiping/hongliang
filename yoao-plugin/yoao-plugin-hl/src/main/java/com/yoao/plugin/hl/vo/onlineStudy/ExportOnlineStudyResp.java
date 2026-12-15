package com.yoao.plugin.hl.vo.onlineStudy;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 线上课程列表导出
 * </p>
 *
 * @since 2026-11-04
 */
@Data
@Schema(description = "线上课程列表导出")
public class ExportOnlineStudyResp implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "专栏编码")
    @ExcelProperty(value = "专栏编码", index = 0)
    private String code;

    @Schema(description = "专栏名称")
    @ExcelProperty(value = "专栏名称", index = 1)
    private String title;

    @Schema(description = "所属学科")
    @ExcelProperty(value = "所属学科", index = 2)
    private String categoryName;

    @Schema(description = "讲师名称")
    @ExcelProperty(value = "讲师名称", index = 3)
    private String lecturerName;

    @Schema(description = "专栏价格（元）")
    @ExcelProperty(value = "专栏价格", index = 4)
    private String unitPrice;

    @Schema(description = "课程类型")
    @ExcelProperty(value = "课程类型", index = 5)
    private String studyTypeName;

    @Schema(description = "子集数")
    @ExcelProperty(value = "子集数", index = 6)
    private Integer subNum;

    @Schema(description = "状态")
    @ExcelProperty(value = "状态", index = 7)
    private String statusName;

    @Schema(description = "创建时间")
    @ExcelProperty(value = "创建时间", index = 8)
    private String createTime;

    @Schema(description = "更新时间")
    @ExcelProperty(value = "更新时间", index = 9)
    private String updateTime;

    @Schema(description = "是否置顶")
    @ExcelProperty(value = "是否置顶", index = 10)
    private String isPrepositionName;
}
