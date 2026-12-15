# yoao-plugin

## 1. 目录导航

- [`../README.md`](../README.md) - 根目录架构与插件装配说明。
- [`yoao-plugin-system/README.md`](yoao-plugin-system/README.md) - 系统管理插件说明。

## 2. 模块职责

`yoao-plugin` 是插件父工程，负责承载各业务域插件：

- `yoao-plugin-api`：插件 SPI 和上下文定义。
- `yoao-plugin-system`：系统管理插件。

## 3. 新增插件

1. 在 `yoao-plugin` 下新增子模块。
2. 在 `yoao-plugin/pom.xml` 注册子模块。
3. 将业务代码迁移到新插件。
4. 增加插件入口类和 `yoao-plugin.json`。
5. 通过主服务 `plugins/` 目录装配。

## 4. 本地开发

建议使用 JDK 17 或 JDK 21。

编译：

```bash
mvn -q -DskipTests compile
```