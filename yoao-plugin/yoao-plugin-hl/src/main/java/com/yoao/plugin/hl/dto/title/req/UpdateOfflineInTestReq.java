package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/25 16:23
 */

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-09-25 16:23
 **/
@Schema(description = "更新线下课程的课中作业 请求参数")
@Data
public class UpdateOfflineInTestReq extends BaseRequest {
    private static final long serialVersionUID = 6843100413720528922L;
    @Schema(description = "线下课程编码")
    private String offlineCode;
    @Schema(description = "线下课程关联信息")
    private List<offlineRelevanceInfo> offlineRelevanceInfoList;
}
