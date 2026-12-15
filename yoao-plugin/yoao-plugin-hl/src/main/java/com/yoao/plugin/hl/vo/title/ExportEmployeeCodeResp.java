package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/8 10:38
 */

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2025-04-08 10:38
 **/
@Schema(description = "员工工号导入")
@Data
public class ExportEmployeeCodeResp implements Serializable {
    private static final long serialVersionUID = 1995559573280680656L;
    @Schema(description = "员工工号")
    @ExcelProperty(value = "员工工号")
    private String employeeCode;
    @Schema(description = "员工姓名")
    @ExcelProperty(value = "员工姓名")
    private String employeeName;
}
