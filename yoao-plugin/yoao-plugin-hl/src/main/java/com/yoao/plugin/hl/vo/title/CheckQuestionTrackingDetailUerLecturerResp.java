package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/3/10 15:37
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
 * @create: 2025-03-10 15:37
 **/
@Schema(description = "查看问题详情--讲师 返回参数")
@Data
public class CheckQuestionTrackingDetailUerLecturerResp implements Serializable {
    private static final long serialVersionUID = -6004348795517584298L;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "客户名称")
    private String customerName;
    @Schema(description = "进度")
    private String schedule;
    @Schema(description = "状态--字典值")
    private String status;
    @Schema(description = "状态")
    private String statusName;
    @Schema(description = "问题信息")
    private List<UaQuestionInfo> uaQuestionInfos;
}
