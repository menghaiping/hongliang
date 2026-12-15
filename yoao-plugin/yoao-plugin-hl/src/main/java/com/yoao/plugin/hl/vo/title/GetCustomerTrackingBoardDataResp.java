package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/3/11 8:52
 */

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
 * @create: 2025-03-11 08:52
 **/
@Schema(description = "获取客户问题看板数据返回参数")
@Data
public class GetCustomerTrackingBoardDataResp implements Serializable {
    private static final long serialVersionUID = 6330625268474254140L;
    @Schema(description = "提交客户数")
    private Integer submitCustomerNum = 0;
    @Schema(description = "提交问题数")
    private Integer submitQuestionTrackingNum = 0;
    @Schema(description = "已解决数")
    private Integer resolvedNum = 0;
    @Schema(description = "未解决数")
    private Integer unResolvedNum = 0;
}
