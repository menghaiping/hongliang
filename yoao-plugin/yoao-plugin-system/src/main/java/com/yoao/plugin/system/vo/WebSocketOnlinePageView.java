package com.yoao.plugin.system.vo;

import com.yoao.boot.common.PageResult;
import com.yoao.boot.websocket.registry.WebSocketSessionInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

@Data
@Schema(description = "在线会话分页结果")
public class WebSocketOnlinePageView {

    @Schema(description = "在线用户数", example = "3")
    private Integer onlineUserCount;

    @Schema(description = "在线会话数", example = "5")
    private Integer onlineSessionCount;

    @Schema(description = "在线用户 ID 列表")
    private List<Long> onlineUserIds;

    @Schema(description = "在线会话分页数据")
    private PageResult<WebSocketSessionInfo> sessions;
}