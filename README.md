# yoao-master 系统开发与插件装配说明

## 1. 目录导航

- [`yoao-base`](yoao-base/README.md) - 通用基础能力。
- [`yoao-plugin`](yoao-plugin/README.md) - 插件父工程。
  - [`yoao-plugin-api`](yoao-plugin/yoao-plugin-api)
  - [`yoao-plugin-system`](yoao-plugin/yoao-plugin-system/README.md)
- [`yoao-admin-service`](yoao-admin-service) - 主服务，只负责启动、基础能力和插件装配。

## 2. 架构说明

当前项目采用“主服务 + 插件模块”的方式组织：

- 主服务只保留启动器、插件加载器、插件管理接口和公共基础能力。
- 业务功能按域拆分到 `yoao-plugin/*`。
- 系统管理相关能力已迁移到 `yoao-plugin/yoao-plugin-system`。

## 3. 插件怎么装配

系统采用“条件装配 + 运行时加载”的方式。

### 3.1 插件包位置

主服务默认从 `plugins/` 目录加载插件 jar，也可以通过参数指定：

```bash
-Dyoao.plugin.dir=D:\apps\yoao\plugins
```

### 3.2 插件描述文件

每个插件 jar 内必须包含 `yoao-plugin.json`，例如：

```json
{
  "id": "system",
  "name": "系统管理",
  "version": "1.0.0",
  "mainClass": "com.yoao.plugin.system.SystemPlugin",
  "autoConfiguration": "com.yoao.plugin.system.SystemPluginAutoConfiguration",
  "dependsOn": [],
  "system": ["yoao-admin"],
  "order": 1,
  "enabled": true
}
```

### 3.3 启动流程

1. 主服务先启动。
2. 主服务扫描 `plugins/` 里的 jar。
3. 读取每个插件的 `yoao-plugin.json`。
4. 按依赖关系和 `order` 排序。
5. 装载插件类并执行 `start()`。
6. 关闭时按逆序执行 `stop()`。

## 4. 如何只发布插件内容，主服务不影响

推荐方案：

- 主服务只保留插件加载器、插件管理接口和基础能力。
- 业务代码全部放进 `yoao-plugin/*`。
- 发布时只替换插件 jar，不重新发布主服务。
- 主服务启动后通过 `plugins/` 目录热加载插件。

这样做的好处是：

- 主服务发布频率低。
- 插件可以独立迭代。
- 系统管理、订单、商品等功能可以按模块单独交付。

## 5. 本地开发

建议使用 JDK 17 或 JDK 21。

编译：

```bash
mvn -q -DskipTests compile
```

如果你的 Maven 默认不是 17，请先切换 `JAVA_HOME`。

## 6. 新增一个插件怎么做

例如新增订单插件：

1. 在 `yoao-plugin` 下创建 `yoao-plugin-order`。
2. 在根 `pom.xml` 中注册模块。
3. 在 `yoao-plugin/pom.xml` 中注册模块。
4. 把订单相关 controller/service/mapper/dto/entity 迁移进去。
5. 增加 `OrderPlugin` 和 `OrderPluginAutoConfiguration`。
6. 在插件 jar 中放入 `yoao-plugin.json`。
7. 把 jar 放到 `plugins/` 目录后启动主服务。

## 7. 插件管理接口

主服务已提供：

- `GET /api/admin/plugins`：插件列表
- `GET /api/admin/plugins/{id}`：插件详情
- `POST /api/admin/plugins/reload`：重载插件

## 8. 相关文档

- [`yoao-plugin-system/README.md`](yoao-plugin/yoao-plugin-system/README.md)

## 9. 代码约定

- 插件优先保持独立包结构。
- 公共基础能力继续放在 `yoao-base`。
- 主服务不要再直接承载业务 controller。
- 新功能优先进入对应插件模块。
