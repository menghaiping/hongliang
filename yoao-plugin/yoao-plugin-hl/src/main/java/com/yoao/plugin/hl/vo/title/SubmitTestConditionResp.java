package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/10/15 16:15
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
 * @create: 2024-10-15 16:15
 **/
@Schema(description = "提交作业情况请求参数")
@Data
public class SubmitTestConditionResp implements Serializable {
    private static final long serialVersionUID = 8059143113171336167L;

    @Schema(description = "桌长")
    private String tableLeader;

    @Schema(description = "组号")
    private String groupNumber;

    @Schema(description = "人数")
    private Integer peopleNum;

    @Schema(description = "1.桌长 2.助教")
    private Integer type;

    @Schema(description = "提交信息")
    private List<SubmitTestInfo> submitTestInfos;
}
