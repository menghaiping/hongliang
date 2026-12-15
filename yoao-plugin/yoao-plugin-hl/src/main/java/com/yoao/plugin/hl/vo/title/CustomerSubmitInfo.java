package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/11/13 10:28
 */

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-11-13 10:28
 **/
@Schema(description = "客户提交信息 返回参数")
@Data
public class CustomerSubmitInfo {
    @Schema(description = "试卷版本")
    private String paperVersionsCode;

    @Schema(description = "答题入口编码")
    private String entranceCode;

    @Schema(description = "答题入口来源")
    private String entranceSource;
}
