package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/17 9:24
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
 * @create: 2025-04-17 09:24
 **/
@Schema(description = "解析Excel返回参数")
@Data
public class ExcelData implements Serializable {
    private static final long serialVersionUID = 3668618336598494367L;
    @Schema(description = "行")
    private Integer row;
    @Schema(description = "格信息")
    private List<ExcelCell> excelCellList;
}
