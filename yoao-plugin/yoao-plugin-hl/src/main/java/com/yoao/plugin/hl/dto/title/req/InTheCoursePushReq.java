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
@Schema(description = "课中作业推送 请求参数")
@Data
public class InTheCoursePushReq extends BaseRequest {
    private static final long serialVersionUID = 3982602989464598629L;

    @Schema(description = "试卷编码")
    private String paperCode;

    @Schema(description = "版本号")
    private String versionCode;

    @Schema(description = "作业名称")
    private String paperName;

    @Schema(description = "关联的课期或直播编码")
    private String liveOrLessonCode;

    @Schema(description = "关联的课期或直播名称")
    private String liveOrLessonName;
}
