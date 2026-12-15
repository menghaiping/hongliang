package com.yoao.plugin.system.controller;

import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.websocket.registry.WebSocketSessionInfo;
import com.yoao.boot.websocket.registry.WebSocketUserRegistry;
import com.yoao.boot.websocket.service.WebSocketPushService;
import com.yoao.plugin.system.dto.BroadcastRequest;
import com.yoao.plugin.system.dto.PushToUserRequest;
import com.yoao.plugin.system.dto.WebSocketOnlinePageRequest;
import com.yoao.plugin.system.vo.WebSocketOnlinePageView;
import io.swagger.v3.oas.annotations.Operation;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/system/websocket")
@AuthSystem
public class WebSocketAdminController {

    @Autowired
    private WebSocketUserRegistry userRegistry;

    @Autowired
    private WebSocketPushService pushService;

    @GetMapping("/online")
    @Operation(summary = "分页查询在线会话")
    public ApiResponse<WebSocketOnlinePageView> online(@Valid WebSocketOnlinePageRequest request) {
        List<WebSocketSessionInfo> sessions = new ArrayList<WebSocketSessionInfo>(userRegistry.listSessionInfos());
        sessions.sort(Comparator
            .comparing(WebSocketSessionInfo::getConnectedAt, Comparator.nullsLast(Comparator.reverseOrder()))
            .thenComparing(WebSocketSessionInfo::getUserId, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(WebSocketSessionInfo::getSessionId, Comparator.nullsLast(Comparator.naturalOrder())));

        long pageNum = request.getPageNum();
        long pageSize = request.getPageSize();
        int fromIndex = (int) Math.max(0L, (pageNum - 1L) * pageSize);
        int toIndex = Math.min(sessions.size(), fromIndex + (int) pageSize);
        List<WebSocketSessionInfo> records = fromIndex >= sessions.size()
            ? Collections.<WebSocketSessionInfo>emptyList()
            : sessions.subList(fromIndex, toIndex);

        WebSocketOnlinePageView result = new WebSocketOnlinePageView();
        result.setOnlineUserCount(userRegistry.onlineUserCount());
        result.setOnlineSessionCount(userRegistry.onlineSessionCount());
        result.setOnlineUserIds(userRegistry.onlineUserIds());
        result.setSessions(new PageResult<WebSocketSessionInfo>(pageNum, pageSize, sessions.size(), records));
        return ApiResponse.ok(result);
    }

    @PostMapping("/broadcast")
    @Operation(summary = "广播消息")
    public ApiResponse<Void> broadcast(@Valid @RequestBody BroadcastRequest request) {
        pushService.broadcast(request.getType(), request.getPayload());
        return ApiResponse.ok("sent", null);
    }

    @PostMapping("/push")
    @Operation(summary = "向指定用户推送消息")
    public ApiResponse<Void> pushToUser(@Valid @RequestBody PushToUserRequest request) {
        pushService.sendToUser(request.getUserId(), request.getType(), request.getPayload());
        return ApiResponse.ok("sent", null);
    }
}
