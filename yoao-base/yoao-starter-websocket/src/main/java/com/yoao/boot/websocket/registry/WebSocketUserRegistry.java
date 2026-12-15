package com.yoao.boot.websocket.registry;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

/**
 * WebSocket会话注册表。
 */
@Component
public class WebSocketUserRegistry {

    private final Map<String, WebSocketSession> sessionMap = new ConcurrentHashMap<String, WebSocketSession>();
    private final Map<Long, Map<String, WebSocketSession>> userSessionMap = new ConcurrentHashMap<Long, Map<String, WebSocketSession>>();
    private final Map<String, WebSocketSessionInfo> sessionInfoMap = new ConcurrentHashMap<String, WebSocketSessionInfo>();

    /**
     * 注册会话。
     */
    public void register(WebSocketSession session, WebSocketPrincipal principal) {
        sessionMap.put(session.getId(), session);
        sessionInfoMap.put(session.getId(), new WebSocketSessionInfo(
            session.getId(),
            principal.getUserId(),
            principal.getAccount(),
            principal.getUsername(),
            LocalDateTime.now()
        ));
        if (principal.getUserId() != null) {
            userSessionMap.computeIfAbsent(principal.getUserId(), key -> new ConcurrentHashMap<String, WebSocketSession>())
                .put(session.getId(), session);
        }
    }

    /**
     * 注销会话。
     */
    public void unregister(WebSocketSession session) {
        sessionMap.remove(session.getId());
        WebSocketSessionInfo info = sessionInfoMap.remove(session.getId());
        if (info == null || info.getUserId() == null) {
            return;
        }
        Map<String, WebSocketSession> userSessions = userSessionMap.get(info.getUserId());
        if (userSessions != null) {
            userSessions.remove(session.getId());
            if (userSessions.isEmpty()) {
                userSessionMap.remove(info.getUserId());
            }
        }
    }

    /**
     * 根据用户ID获取会话集合。
     */
    public Collection<WebSocketSession> getSessionsByUserId(Long userId) {
        Map<String, WebSocketSession> sessions = userSessionMap.get(userId);
        return sessions == null ? Collections.<WebSocketSession>emptyList() : sessions.values();
    }

    /**
     * 获取全部会话。
     */
    public Collection<WebSocketSession> getAllSessions() {
        return sessionMap.values();
    }

    /**
     * 获取所有会话信息。
     */
    public List<WebSocketSessionInfo> listSessionInfos() {
        return new ArrayList<WebSocketSessionInfo>(sessionInfoMap.values());
    }

    /**
     * 获取在线用户数。
     */
    public int onlineUserCount() {
        return userSessionMap.size();
    }

    /**
     * 获取在线会话数。
     */
    public int onlineSessionCount() {
        return sessionMap.size();
    }

    /**
     * 获取在线用户ID列表。
     */
    public List<Long> onlineUserIds() {
        return userSessionMap.keySet().stream().sorted().collect(Collectors.toList());
    }
}