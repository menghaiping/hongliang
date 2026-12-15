# yoao-base

## 1. 目录导航

- [`../README.md`](../README.md) - 根目录架构与插件装配说明。

## 2. 模块职责

`yoao-base` 提供项目通用基础能力：

- `yoao-common`：统一返回、异常、分页、请求基类、校验等。
- `yoao-starter-auth`：鉴权、JWT、登录态、权限校验等。
- `yoao-starter-cache`：Redis、缓存键、权限缓存等。
- `yoao-starter-datasource`：数据源、MyBatis-Plus、动态数据源等。
- `yoao-starter-mongo-log`：操作日志、审计日志等。
- `yoao-starter-mq`：RocketMQ 支持。
- `yoao-starter-websocket`：WebSocket 支持。

## 3. 使用方式

这些模块通常被 `yoao-admin-service` 或 `yoao-plugin/*` 依赖。

## 4. 本地开发

建议使用 JDK 17 或 JDK 21。

编译：

```bash
mvn -q -DskipTests compile
```