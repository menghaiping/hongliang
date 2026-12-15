package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-07 08:46
 **/
@Schema(description = "移动端问题详情返回参数")
@Data
public class UaQuestionTrackingDetailResp implements Serializable {
    private static final long serialVersionUID = 4253751777644685202L;
    @Schema(description = "进度")
    private String schedule;
    @Schema(description = "问题信息")
    private List<UaQuestionInfo> uaQuestionInfos;
    @Schema(description = "是否是自己")
    private String isOneself;
}
