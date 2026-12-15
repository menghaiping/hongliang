# yoao-starter-message

统一消息模块，用于在业务侧通过一套入口发送短信、微信公众号消息、微信小程序订阅消息、邮件等消息。
当前版本已完全替代旧的 `yoao-starter-sms`，不再保留 `SmsClient`、短信验证码专用服务、`SmsDispatchOptions` 等旧入口。

## 1. 模块定位

- 统一封装各消息渠道，业务侧主要面向 `MessageClient`。
- 验证码场景由业务方自行组织参数、缓存和校验逻辑。
- 短信通道内部通过 `SmsProviderSender` 抽象服务商，内置阿里云和火山引擎两种实现。
- 支持直接发送和 MQ 投递两种模式。

## 2. 核心能力

- `MessageClient`：统一消息发送入口。
- `MessageTemplateResolver`：统一解析 `app.message.templates.*` 下的模板配置。
- `MessageDispatchGateway`：统一投递网关，默认支持直接发送和 RocketMQ 发送。
- `MessageSender`：渠道发送器接口。
- `SmsProviderSender`：短信服务商接口。

## 3. 依赖引入

```xml
<dependency>
    <groupId>com.yoao</groupId>
    <artifactId>yoao-starter-message</artifactId>
    <version>${project.version}</version>
</dependency>
```

## 4. 配置示例

```yml
app:
  message:
    enabled: true
    sms:
      enabled: true
      provider: aliyun
      aliyun:
        sign-name: ALIYUN_SIGN
        access-key-id: your-ak
        access-key-secret: your-sk
        region-id: cn-hangzhou
        endpoint: dysmsapi.aliyuncs.com
      volcengine:
        sign-name: VOLC_SIGN
        access-key: your-ak
        secret-key: your-sk
        region: cn-north-1
        service: volcSMS
        endpoint: https://open.volcengineapi.com
        path: /
        action: SendSms
        version: 2020-01-01
    email:
      enabled: true
      from: no-reply@example.com
      reply-to: support@example.com
    templates:
      verify-code:
        sms:
          template-code: SMS_123456789
          content: Your code is ${code}
          content-param-name: content
      account-created:
        email:
          subject: "Welcome, ${name}"
          content: "<p>Hello ${name}, your account is ready.</p>"
          html: true
```

邮件发送还需要配置 Spring Boot 的 SMTP 连接信息：

```yml
spring:
  mail:
    host: smtp.example.com
    port: 465
    username: no-reply@example.com
    password: your-password
    properties:
      mail.smtp.auth: true
      mail.smtp.ssl.enable: true
```

### 4.1 火山引擎短信配置说明

- `app.message.sms.volcengine.access-key`：AccessKey。
- `app.message.sms.volcengine.secret-key`：SecretKey。
- `app.message.sms.volcengine.region`：默认 `cn-north-1`。
- `app.message.sms.volcengine.service`：默认 `volcSMS`。
- `app.message.sms.volcengine.endpoint`：短信接口地址。
- `app.message.sms.volcengine.payload-template`：请求体模板。

## 5. 核心入口

- `MessageClient#send`：按模板 + 渠道定义统一发送。
- `MessageClient#sendChannel`：已构建好单渠道请求时直接发送。
- 验证码场景：由业务方在上层服务中自行封装发送、缓存和校验逻辑。

## 6. 调用示例

### 6.1 发送验证码

```java
import com.yoao.boot.message.model.MessageChannel;
import com.yoao.boot.message.model.MessageChannelRequest;
import com.yoao.boot.message.model.MessageSendRequest;
import com.yoao.boot.message.service.MessageClient;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

Map<String, String> params = new LinkedHashMap<String, String>();
params.put("code", code);

messageClient.send(new MessageSendRequest(
    "verify-code",
    params,
    Collections.singletonList(MessageChannelRequest.of(MessageChannel.SMS, phone))
));
```

### 6.2 使用 MQ 投递

```java
import com.yoao.boot.message.dispatch.MessageDispatchOptions;

MessageDispatchOptions options = MessageDispatchOptions.builder()
    .topic("yoao-system-topic")
    .tag("message")
    .mqEnabled(true)
    .build();

messageClient.send(request, options);
```

### 6.3 发送邮件

```java
Map<String, String> params = new LinkedHashMap<String, String>();
params.put("name", "Alice");

messageClient.send(new MessageSendRequest(
    "account-created",
    params,
    Collections.singletonList(MessageChannelRequest.of(MessageChannel.EMAIL, "alice@example.com"))
));
```

## 7. 扩展说明

### 7.1 新增短信服务商

- 实现 `SmsProviderSender` 接口。
- 在 `provider()` 中返回新的服务商编码。
- 在 `send()` 中实现对应平台的 API 调用。

### 7.2 新增全新渠道

- 在 `MessageChannel` 中增加新的渠道枚举。
- 实现 `MessageSender` 接口。
- 在 `MessageTemplateResolver` 中补充新渠道解析逻辑。

## 8. 迁移说明

- `yoao-starter-sms`：已经被 `yoao-starter-message` 替代。
- `SmsClient`：请替换为 `MessageClient`。
- 验证码专用发送能力：请迁移为业务侧基于 `MessageClient` 的通用封装。
- `SmsDispatchOptions`：请替换为 `MessageDispatchOptions`。
- `app.auth.sms.*`：请迁移到 `app.message.*`。

## 9. 使用建议

- 验证码场景建议由业务代码统一封装，消息模块只负责通用发送能力。
- 业务通知场景优先面向 `MessageSendRequest` + 模板配置开发。
- 如果需要异步发送，优先通过 `MessageDispatchOptions` 或 `RocketMqSendConfig` 进行 MQ 投递。
