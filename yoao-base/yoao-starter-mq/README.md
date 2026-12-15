# yoao-starter-mq

## 1. 模块说明

`yoao-starter-mq` 为项目提供基于 RocketMQ 的统一消息发送能力。

当前模块的设计目标是：
- 业务模块只关心自己要发送什么消息
- `yoao-starter-mq` 负责统一处理 RocketMQ 的发送动作
- 允许上层既使用简化调用方式，也保留自定义 `RocketMqSendConfig` 的能力

## 2. 依赖引入

在业务模块的 `pom.xml` 中引入：

```xml
<dependency>
    <groupId>com.yoao</groupId>
    <artifactId>yoao-starter-mq</artifactId>
    <version>${project.version}</version>
</dependency>
```

## 3. 前置配置

本模块已经封装了消息发布接口，但 RocketMQ 服务本身仍然依赖 `rocketmq-spring-boot-starter` 的底层配置。

例如：

```yml
rocketmq:
  name-server: 127.0.0.1:9876
  producer:
    group: yoao-demo-producer
```

说明：
- `rocketmq.name-server` 是 RocketMQ NameServer 地址
- `rocketmq.producer.group` 是生产者组
- 这些配置属于 RocketMQ 官方 starter 的配置，不属于 `yoao-starter-mq` 自定义配置

## 4. 核心类说明

### 4.1 `MessagePublisher`

统一的消息发布接口，适合业务模块直接依赖。

主要方法：

```java
<T> void syncPublish(MessageDestination destination, String eventType, T body);
<T> void syncPublish(RocketMqSendConfig config, String eventType, T body);
<T> void syncPublish(RocketMqSendConfig config, String eventType, T body, long timeoutMillis);

<T> void asyncPublish(MessageDestination destination, String eventType, T body);
<T> void asyncPublish(RocketMqSendConfig config, String eventType, T body);

void delayPublish(MessageDestination destination, String eventType, Object body, int delayLevel);
void delayPublish(RocketMqSendConfig config, String eventType, Object body, int delayLevel);
```

### 4.2 `MessageDestination`

用于描述业务语义上的消息投递目标。

```java
new MessageDestination("topic-name", "tag-name")
```

字段说明：
- `topic`：RocketMQ 主题
- `tag`：RocketMQ 标签

适合绝大多数普通业务调用。

### 4.3 `RocketMqSendConfig`

用于直接控制 RocketMQ 发送参数。

```java
new RocketMqSendConfig(true, "topic-name", "tag-name")
```

字段说明：
- `enabled`：是否启用此次发送
- `topic`：RocketMQ 主题
- `tag`：RocketMQ 标签

适合需要由生产者自行控制是否发送、投递到哪个 topic/tag 的场景。

### 4.4 `RocketMqMessageService`

`MessagePublisher` 的默认实现。

它内部会自动：
- 校验 topic 是否为空
- 包装统一的 `MessagePayload`
- 调用 RocketMQTemplate 发送消息

## 5. 使用方式

### 5.1 推荐方式：使用 `MessageDestination`

这种方式更适合业务模块，只需要关心自己的目标主题和标签。

```java
import com.yoao.boot.mq.MessageDestination;
import com.yoao.boot.mq.MessagePublisher;
import org.springframework.stereotype.Service;

@Service
public class OrderMqService {

    private static final MessageDestination ORDER_CREATED_DESTINATION =
        new MessageDestination("yoao-order-topic", "order-created");

    private final MessagePublisher messagePublisher;

    public OrderMqService(MessagePublisher messagePublisher) {
        this.messagePublisher = messagePublisher;
    }

    public void sendOrderCreated(OrderCreatedEvent event) {
        messagePublisher.asyncPublish(ORDER_CREATED_DESTINATION, "ORDER_CREATED", event);
    }
}
```

### 5.2 保留控制能力：使用 `RocketMqSendConfig`

如果生产者需要自行控制发送开关、topic、tag，可以直接传 `RocketMqSendConfig`。

```java
import com.yoao.boot.mq.MessagePublisher;
import com.yoao.boot.mq.RocketMqSendConfig;
import org.springframework.stereotype.Service;

@Service
public class CustomMqService {

    private final MessagePublisher messagePublisher;

    public CustomMqService(MessagePublisher messagePublisher) {
        this.messagePublisher = messagePublisher;
    }

    public void send(boolean enabled, String topic, String tag, Object body) {
        RocketMqSendConfig config = new RocketMqSendConfig(enabled, topic, tag);
        messagePublisher.asyncPublish(config, "CUSTOM_EVENT", body);
    }
}
```

### 5.3 同步发送示例

```java
RocketMqSendConfig config = new RocketMqSendConfig(true, "yoao-system-topic", "sync-demo");
messagePublisher.syncPublish(config, "SYNC_EVENT", body);
```

带超时时间：

```java
RocketMqSendConfig config = new RocketMqSendConfig(true, "yoao-system-topic", "sync-demo");
messagePublisher.syncPublish(config, "SYNC_EVENT", body, 8000L);
```

### 5.4 延迟消息示例

```java
MessageDestination destination = new MessageDestination("yoao-system-topic", "delay-demo");
messagePublisher.delayPublish(destination, "DELAY_EVENT", body, 3);
```

说明：
- `delayLevel` 的取值遵循 RocketMQ 的延迟级别规则
- 具体支持哪些延迟级别，以当前 RocketMQ 服务端配置为准

## 6. 消息体结构

模块内部会统一把消息包装成 `MessagePayload<T>`：

```java
public class MessagePayload<T> {
    private String eventType;
    private T body;
    private LocalDateTime createTime;
    private String traceId;
}
```

字段说明：
- `eventType`：事件类型，供消费端区分消息含义
- `body`：业务消息体
- `createTime`：消息创建时间
- `traceId`：消息跟踪 ID

## 7. 消费端示例

消费端可直接监听 `MessagePayload<T>`：

```java
import com.yoao.boot.mq.MessagePayload;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

@Component
@RocketMQMessageListener(
    topic = "yoao-order-topic",
    consumerGroup = "yoao-order-consumer",
    selectorExpression = "order-created"
)
public class OrderCreatedConsumer implements RocketMQListener<MessagePayload<OrderCreatedEvent>> {

    @Override
    public void onMessage(MessagePayload<OrderCreatedEvent> message) {
        OrderCreatedEvent body = message.getBody();
        // 处理业务逻辑
    }
}
```

## 8. 与短信模块配合示例

`yoao-starter-message` 当前已经基于本模块做了封装。

普通用法：

```java
messageClient.send(request);
```

使用短信模块自己的投递选项：

```java
MessageDispatchOptions options = MessageDispatchOptions.builder()
    .topic("yoao-system-topic")
    .tag("sms")
    .mqEnabled(true)
    .build();

messageClient.send(request, options);
```

说明：
- 业务模块优先依赖自己领域的服务封装，例如认证域自己的短信验证码服务
- 只有在需要直接操作 MQ 的场景下，再直接依赖 `MessagePublisher`

## 9. 使用建议

建议优先级如下：

1. 业务模块优先使用自己领域内的服务封装
2. 需要通用发送能力时，优先使用 `MessageDestination`
3. 只有在确实需要自行控制发送参数时，才直接使用 `RocketMqSendConfig`

这样可以同时保证：
- 业务模块调用简单
- 模块职责清晰
- 仍然保留高级自定义能力
## 10. 常见问题

- `yoao-starter-mq` 本身只负责把消息发到 RocketMQ，不会主动在业务控制台打印“队列消息内容”。
- 业务服务里要配置的是顶层 `rocketmq.name-server` / `rocketmq.producer.group`，不是 `app.rocketmq`。
- 如果没有激活包含顶层 `rocketmq` 的 profile，`RocketMQTemplate` 可能不会创建，`MessagePublisher` 也不会生效。
- 想确认是否真的发出去了，可以把 `logging.level.com.yoao.boot.mq=DEBUG` 打开，看发送成功、失败或跳过的日志。
