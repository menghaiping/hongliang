package com.yoao.plugin.hl.dto.title.req;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @author cc
 * @description:
 * @date 2024/10/16 10:12
 */
@Schema(description = "推送问卷或者作业消息-请求参数")
@Data
public class SendVoteOrPaperMessageReq extends BaseRequest {
    private static final long serialVersionUID = 3982602989464598629L;
    @Schema(description = "客户编码-发送单个的时候传或者发送不同人的归属的时候传")
    private String customerCode;
    @Schema(description = "客户编码-批量的时候传")
    private List<String> customerCodeList;
/*
    @Schema(description = "提交进度,发送作业消息的传")
    private String commitProcess;
*/
    @Schema(description = "作业名称")
    private String paperName;
    @Schema(description = "问题code(voteCode)、直播code(liveSceneCode)、课期code(offlineLessonCode)、作业code(paperCode),发送不同消息传不同的code")
    private String relationCode;
    @Schema(description = "问题、直播、课期、作业图片,发送不同消息传不同的图片，没传会使用默认图片")
    private String relationImg;
    @Schema(description = "直播或课期名称")
    private String liveOrCourseName;
    @Schema(description = "答题入口编码")
    private String entranceCode;
    @Schema(description = "答题入口来源 父：117241388026158888999898")
    private String entranceSource;

    @Schema(description = "版本号")
    private String paperVersionsCode;

}
