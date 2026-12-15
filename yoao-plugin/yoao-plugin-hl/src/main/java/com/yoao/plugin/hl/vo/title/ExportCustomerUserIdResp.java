package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/8 11:27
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
 * @create: 2025-04-08 11:27
 **/
@Schema(description = "导入客户ID获取客户编码")
@Data
public class ExportCustomerUserIdResp implements Serializable {
    private static final long serialVersionUID = -9083742001036834138L;
    @Schema(description = "客户ID")
    @ExcelProperty(value = "客户ID")
    private Long customerUserId;
    @Schema(description = "客户姓名")
    @ExcelProperty(value = "客户姓名")
    private String customerName;
}
