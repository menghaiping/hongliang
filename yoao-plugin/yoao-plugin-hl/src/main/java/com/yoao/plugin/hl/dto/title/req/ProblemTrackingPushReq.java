package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: liufei
 *
 * @create: 2024-09-11 17:11
 **/
@Schema(description = "问题跟踪推送 请求参数")
@Data
public class ProblemTrackingPushReq extends BaseRequest {
    private static final long serialVersionUID = 3982602989464598629L;

    @Schema(description = "问题编码")
    private String paperCode;

    @Schema(description = "客户编码")
    private String customerCode;

    @Schema(description = "推送类型: 课期未提交问题:117290429892528071835291,课期已提交问题:117290431983698071147889,直播提交问题:117290433131128071247974, 业务员分享问题:117290434142828071417200, 客户提交问题:117290435086888071454319")
    private String pushType;

    @Schema(description = "关联的课期或直播编码")
    private String liveOrLessonCode;

    @Schema(description = "关联的课期或直播名称")
    private String liveOrLessonName;
}
