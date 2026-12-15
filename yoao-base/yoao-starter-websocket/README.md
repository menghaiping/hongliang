# yoao-starter-websocket

`yoao-starter-websocket` 是一个基于 Spring WebSocket 的轻量封装模块，用来快速接入系统内的实时消息能力。

它当前提供了这些基础能力：

- 自动注册 WebSocket 端点
- 建立连接后自动返回 `connected` 消息
- 内置 `ping/pong` 心跳交互
- 基于消息 `type` 的处理器分发机制
- 服务端按用户推送、广播推送
- 在线会话注册与查询
- 可选 SockJS 支持

## 1. 模块结构

当前代码已按功能拆分为以下包：

- `com.yoao.boot.websocket.config`
  - `WebSocketConfig`
  - `WebSocketProperties`
- `com.yoao.boot.websocket.handshake`
  - `AuthHandshakeHandler`
  - `JwtHandshakeInterceptor`
- `com.yoao.boot.websocket.handler`
  - `SystemWebSocketHandler`
- `com.yoao.boot.websocket.message`
  - `DefaultWebSocketMessageDispatcher`
  - `WebSocketInboundMessage`
  - `WebSocketMessage`
  - `WebSocketMessageHandler`
- `com.yoao.boot.websocket.registry`
  - `WebSocketPrincipal`
  - `WebSocketSessionInfo`
  - `WebSocketUserRegistry`
- `com.yoao.boot.websocket.service`
  - `WebSocketPushService`

## 2. 快速使用

### 2.1 引入模块

在使用方模块中引入依赖：

```xml
<dependency>
    <groupId>com.yoao</groupId>
    <artifactId>yoao-starter-websocket</artifactId>
    <version>${project.version}</version>
</dependency>
```

### 2.2 配置 WebSocket

在 `application.yml` 中增加配置：

```yaml
app:
  websocket:
    endpoint: /ws
    allowed-origins: "*"
    heartbeat-seconds: 30
    enable-sockjs: false
```

配置说明：

- `endpoint`: WebSocket 连接地址，默认 `/ws`
- `allowed-origins`: 允许的来源，默认 `*`
- `heartbeat-seconds`: 心跳间隔秒数，当前主要作为预留配置
- `enable-sockjs`: 是否启用 SockJS，默认 `false`

### 2.3 建立连接

前端直接连接：

```javascript
const socket = new WebSocket("ws://127.0.0.1:8080/ws");

socket.onopen = () => {
  console.log("websocket connected");
};

socket.onmessage = (event) => {
  const message = JSON.parse(event.data);
  console.log("received:", message);
};

socket.onclose = () => {
  console.log("websocket closed");
};

socket.onerror = (error) => {
  console.error("websocket error:", error);
};
```

如果开启了 SockJS：

```javascript
import SockJS from "sockjs-client";

const socket = new SockJS("http://127.0.0.1:8080/ws");

socket.onopen = () => {
  console.log("sockjs connected");
};

socket.onmessage = (event) => {
  const message = JSON.parse(event.data);
  console.log("received:", message);
};
```

## 3. 默认消息格式

服务端返回消息结构：

```json
{
  "type": "connected",
  "payload": {
    "sessionId": "abc123",
    "userId": null,
    "account": "ws_xxx",
    "username": "ws_xxx",
    "connectedAt": "2026-07-01T10:00:00"
  },
  "timestamp": "2026-07-01T10:00:00"
}
```

其中：

- `type`: 消息类型
- `payload`: 消息体
- `timestamp`: 服务端发送时间

客户端发给服务端的入站消息结构：

```json
{
  "type": "ping",
  "payload": null
}
```

对应 Java 类：

- 入站消息：`WebSocketInboundMessage`
- 出站消息：`WebSocketMessage<T>`

## 4. 默认行为

### 4.1 建连成功

连接建立后，服务端会自动返回一条 `connected` 消息。

返回内容是 `WebSocketSessionInfo`，包含：

- `sessionId`
- `userId`
- `account`
- `username`
- `connectedAt`

### 4.2 心跳

客户端发送：

```json
{
  "type": "ping",
  "payload": null
}
```

服务端返回：

```json
{
  "type": "pong",
  "payload": null,
  "timestamp": "2026-07-01T10:00:00"
}
```

### 4.3 未支持消息类型

如果客户端发送了没有处理器支持的消息类型，服务端会返回：

```json
{
  "type": "unsupported",
  "payload": "your_message_type",
  "timestamp": "2026-07-01T10:00:00"
}
```

## 5. 自定义消息处理

模块内部通过 `WebSocketMessageHandler` 做消息分发。  
你只需要实现这个接口并注册为 Spring Bean，就可以接收指定类型的消息。

示例：

```java
package com.example.demo.websocket;

import com.yoao.boot.websocket.message.WebSocketInboundMessage;
import com.yoao.boot.websocket.message.WebSocketMessageHandler;
import com.yoao.boot.websocket.registry.WebSocketPrincipal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class NoticeMessageHandler implements WebSocketMessageHandler {

    @Override
    public boolean supports(String messageType) {
        return "notice".equalsIgnoreCase(messageType);
    }

    @Override
    public void handle(WebSocketPrincipal principal, WebSocketInboundMessage message) {
        log.info("收到消息, principal={}, payload={}", principal.getName(), message.getPayload());
    }
}
```

处理流程说明：

1. 客户端发送 `type`
2. `SystemWebSocketHandler` 接收文本消息
3. `DefaultWebSocketMessageDispatcher` 遍历所有 `WebSocketMessageHandler`
4. 找到 `supports(type)` 返回 `true` 的处理器
5. 调用对应处理器的 `handle(...)`

## 6. 服务端主动推送

模块提供了 `WebSocketPushService`，可以在任意 Spring Bean 中注入使用。

### 6.1 给指定用户推送

```java
import com.yoao.boot.websocket.service.WebSocketPushService;
import org.springframework.stereotype.Service;

@Service
public class DemoNoticeService {

    private final WebSocketPushService webSocketPushService;

    public DemoNoticeService(WebSocketPushService webSocketPushService) {
        this.webSocketPushService = webSocketPushService;
    }

    public void sendToUser(Long userId) {
        webSocketPushService.sendToUser(userId, "notice", "hello user");
    }
}
```

### 6.2 广播推送

```java
webSocketPushService.broadcast("notice", "hello everyone");
```

### 6.3 给某个 session 推送

如果你手上已经拿到了 `WebSocketSession`，也可以直接发送：

```java
webSocketPushService.send(session, "notice", "hello session");
```

## 7. 在线会话管理

模块提供了 `WebSocketUserRegistry` 用于维护在线连接信息。

常用能力：

- `register(session, principal)`: 注册会话
- `unregister(session)`: 注销会话
- `getSessionsByUserId(userId)`: 获取某个用户的全部连接
- `getAllSessions()`: 获取全部连接
- `listSessionInfos()`: 获取全部会话信息
- `onlineUserCount()`: 在线用户数
- `onlineSessionCount()`: 在线会话数
- `onlineUserIds()`: 在线用户 ID 列表

示例：

```java
import com.yoao.boot.websocket.registry.WebSocketUserRegistry;
import org.springframework.stereotype.Service;

@Service
public class OnlineUserQueryService {

    private final WebSocketUserRegistry webSocketUserRegistry;

    public OnlineUserQueryService(WebSocketUserRegistry webSocketUserRegistry) {
        this.webSocketUserRegistry = webSocketUserRegistry;
    }

    public int onlineCount() {
        return webSocketUserRegistry.onlineUserCount();
    }
}
```

## 8. 后台管理接口

系统插件中已经提供了基础管理接口：

- `GET /api/system/websocket/online`
  - 查询在线会话分页数据
- `POST /api/system/websocket/broadcast`
  - 广播消息
- `POST /api/system/websocket/push`
  - 给指定用户推送消息

### 8.1 广播接口示例

请求体：

```json
{
  "type": "notice",
  "payload": {
    "title": "系统通知",
    "content": "今晚 23:00 进行系统维护"
  }
}
```

### 8.2 单用户推送接口示例

请求体：

```json
{
  "userId": 1,
  "type": "notice",
  "payload": {
    "title": "个人通知",
    "content": "您有一条新的审批消息"
  }
}
```

## 9. 当前认证说明

当前握手流程中，`JwtHandshakeInterceptor` 会在握手时为连接生成一个匿名 `WebSocketPrincipal`。

也就是说，模块当前默认行为更接近“匿名连接 + 服务端注册 session”，而不是“基于登录态严格识别真实用户”。

如果你希望接入真实登录用户，可以重点扩展这里：

- `JwtHandshakeInterceptor`
- `AuthHandshakeHandler`
- `WebSocketPrincipal`

常见做法：

1. 从请求头、Cookie 或 Query 参数中取 token
2. 解析 token 并获取用户信息
3. 构造真实的 `WebSocketPrincipal`
4. 放入握手属性中，后续由 `AuthHandshakeHandler` 绑定到连接

## 10. 前端建议

建议前端至少实现以下能力：

- 自动重连
- `ping/pong` 心跳
- 按 `type` 分发消息
- 页面销毁时主动关闭连接

一个简单的前端消息分发示例：

```javascript
socket.onmessage = (event) => {
  const message = JSON.parse(event.data);

  switch (message.type) {
    case "connected":
      console.log("connected:", message.payload);
      break;
    case "pong":
      console.log("heartbeat ok");
      break;
    case "notice":
      console.log("notice:", message.payload);
      break;
    case "unsupported":
      console.warn("unsupported message type:", message.payload);
      break;
    default:
      console.log("unknown message:", message);
  }
};
```

## 11. 注意事项

- 当前模块只处理文本消息，不支持分片消息
- `SystemWebSocketHandler#supportsPartialMessages()` 固定返回 `false`
- `WebSocketPushService` 在发送异常时会静默忽略异常
- `allowed-origins` 在生产环境建议不要长期保持 `*`
- 如果要支持真实用户绑定，建议先完善握手认证逻辑再用于正式业务

## 12. 推荐接入步骤

1. 引入 `yoao-starter-websocket`
2. 配置 `app.websocket`
3. 前端连接 `/ws`
4. 先接通默认 `connected`、`ping/pong`
5. 业务侧实现自己的 `WebSocketMessageHandler`
6. 需要服务端主动通知时注入 `WebSocketPushService`
7. 需要后台运营发送消息时使用 `/api/system/websocket/*` 管理接口

