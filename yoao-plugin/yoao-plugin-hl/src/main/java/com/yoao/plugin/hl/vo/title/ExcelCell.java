package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/17 9:15
 */

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-04-17 09:15
 **/
@Schema(description = "解析Excel返回参数")
@Data
public class ExcelCell implements Serializable {
    private static final long serialVersionUID = -3305740799065286064L;
    @Schema(description = "字体值")
    private String content;
    @Schema(description = "位置")
    private String cell;
    @Schema(description = "字体格式")
    private String fontName;
    @Schema(description = "字体大小")
    private String fontSize;
    @Schema(description = "单元格填充颜色")
    private String fontFillColor;
    @Schema(description = "单元格类型")
    private String cellType;
    @Schema(description = "是否合并单元格")
    private String isMerged;
    @Schema(description = "合并单元格值")
    private String mergedValue;
    @Schema(description = "字体颜色")
    private String fontColor;
    @Schema(description = "字体信息")
    private List<FontDtl> fontInfoList;
    @Schema(description = "边框详情")
    private List<BorderInfo> borderInfoList;
    @Schema(description = "高度")
    private Double rowHeight;
    @Schema(description = "宽度")
    private Double columnWidth;
    @Schema(description = "批注")
    private String comment;
    @Schema(description = "合并单元格位置,例如：从 [A1] 到 [K1]")
    private String mergedSite;
    @Schema(description = "下拉框内容")
    private List<String> dropdownValues;

}
