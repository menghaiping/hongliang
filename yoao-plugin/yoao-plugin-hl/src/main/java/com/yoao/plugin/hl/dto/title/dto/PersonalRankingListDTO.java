package com.yoao.plugin.hl.dto.title.dto;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/11/11 17:51
 */

 
import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-11-11 17:51
 **/
@Schema(description = "个人排行榜返回参数")
@Data
public class PersonalRankingListDTO implements Serializable {
    private static final long serialVersionUID = 4521028924319142996L;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "提交时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
}
