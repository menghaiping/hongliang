package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/11/12 9:12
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
 * @create: 2024-11-12 09:12
 **/
@Schema(description = "小组排行榜返回参数")
@Data
public class GroupRankingListResp implements Serializable {
    private static final long serialVersionUID = 6411243407534577596L;
    @Schema(description = "桌长")
    private String tableLeaderName;
    @Schema(description = "组号")
    private String groupNo;
    @Schema(description = "是否已经完成")
    private String isFinish;
    @Schema(description = "提交人数")
    private Integer submitNum;
    @Schema(description = "提交时间")
    @DateTimeFormat
    private LocalDateTime submitTime;

}
