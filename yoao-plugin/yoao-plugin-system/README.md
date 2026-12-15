# yoao-plugin-system

## 1. 目录导航

- [`../README.md`](../README.md) - 根目录架构和插件装配说明。
- 当前目录：`yoao-plugin-system`。

## 2. 插件职责

`yoao-plugin-system` 是系统管理插件，承载用户、角色、菜单、组织、字典、应用接入、系统监控、WebSocket 等能力。

- 提供系统管理相关 controller、service、mapper、entity、dto、vo。
- 通过 `SystemPluginAutoConfiguration` 完成 Spring 自动装配。
- 通过 `SystemPlugin` 作为插件生命周期入口。

## 3. 插件装配方式

插件由主服务 `yoao-admin-service` 在启动时装载。

插件包内必须包含：

- `yoao-plugin.json`
- 插件主类 `com.yoao.plugin.system.SystemPlugin`
- 自动装配类 `com.yoao.plugin.system.SystemPluginAutoConfiguration`

## 4. 运行时生效方式

主服务启动后会：

1. 扫描插件 jar 或本地插件编译产物。
2. 读取 `yoao-plugin.json`。
3. 按依赖关系和 `order` 排序。
4. 载入插件类并执行 `start()`。
5. 关闭时执行 `stop()`。

## 5. 本地开发

建议使用 JDK 17 或 JDK 21。

编译：

```bash
mvn -q -DskipTests compile
```

打包插件：

```bash
mvn -pl yoao-plugin/yoao-plugin-system -am -DskipTests package
```

## 6. 发布方式

1. 将打包产物复制到主服务的 `plugins/` 目录。
2. 启动主服务。
3. 通过 `/api/admin/plugins` 查看插件状态。

## 7. 依赖说明

- `yoao-plugin-api`：插件接口定义。
- `yoao-common`：统一返回、异常、分页等公共能力。
- `yoao-starter-auth`：鉴权和登录能力。
- `yoao-starter-datasource`：数据库与 MyBatis 支持。
- `yoao-starter-cache`：缓存支持。
- `yoao-starter-websocket`：WebSocket 支持。
