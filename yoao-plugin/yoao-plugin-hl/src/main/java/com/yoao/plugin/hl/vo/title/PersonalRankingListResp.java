package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/11/11 17:43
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
 * @create: 2024-11-11 17:43
 **/
@Schema(description = "个人排行返回参数")
@Data
public class PersonalRankingListResp implements Serializable {
    private static final long serialVersionUID = -2226861701350078006L;
    @Schema(description = "客户名称")
    private String customerName;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "提交时间")
    @DateTimeFormat
    private LocalDateTime submitTime;
    @Schema(description = "客户头像")
    private String headImg;
    @Schema(description = "组号")
    private String groupNo;
}
