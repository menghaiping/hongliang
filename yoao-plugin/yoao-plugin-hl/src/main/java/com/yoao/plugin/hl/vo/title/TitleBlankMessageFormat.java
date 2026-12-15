package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/11/19 10:42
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
 * @create: 2024-11-19 10:42
 **/
@Schema(description = "题库消息返回--火山")
@Data
public class TitleBlankMessageFormat {
    @Schema(description = "消息类型")
    private String msgType;
    @Schema(description = "课期")
    private String lessonCode;
    @Schema(description = "版本编码")
    private String versionsCode;
    @Schema(description = "客户名称")
    private String customerName;
    @Schema(description = "名次")
    private Long index;
}
