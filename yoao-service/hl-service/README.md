# yoao-admin-service

## 1. 目录导航

- [`../README.md`](../README.md) - 根目录架构与插件装配说明。

## 2. 模块职责

`yoao-admin-service` 是主服务，负责：

- 启动 Spring Boot 应用。
- 加载 `yoao-plugin/*` 插件。
- 提供插件管理接口。
- 提供基础 Web、鉴权、数据源和公共能力。

## 3. 插件装配

主服务会从 `plugins/` 目录加载插件，也支持本地开发时直接识别 `yoao-plugin/*/target/classes`。

## 4. 插件管理接口

- `GET /api/admin/plugins`
- `GET /api/admin/plugins/{id}`
- `POST /api/admin/plugins/reload`

## 5. 本地开发

建议使用 JDK 17 或 JDK 21。

编译：

```bash
mvn -q -DskipTests compile
```

## 6. 不同环境部署

先将部署改动合入远端 `master`，并用仓库中的新版 `deploy-hl.sh` 更新服务器上的 `/opt/web/hongliang/deploy-hl.sh`。脚本会使用服务器现有的 Git 凭据，将源码同步到 `/opt/web/hongliang/hongliang`。

在服务器上运行以下命令。

```bash
cd /opt/web/hongliang
bash deploy-hl.sh test
```

其他环境可将 `test` 换成 `dev` 或 `prod`。

发布脚本使用一次性 Maven 容器打包，下载的依赖保存在宿主机 `/opt/.m2/repository`，与使用相同缓存路径的 kdd_plus 项目共享。可通过 `MAVEN_CACHE_DIR` 指定其他缓存根目录。Maven 打包超时时间通过 `MAVEN_BUILD_TIMEOUT` 设置，默认 30000 秒。

Maven 下载时等待远端数据的超时为 60 秒。打包阶段可按 `Ctrl+C` 取消，脚本会退出并清理本次构建容器，已缓存的依赖可在下次部署时复用。

成功打包后，脚本使用生成的主服务和三个插件 JAR 构建运行镜像，再执行原有的容器发布流程。构建临时目录在部署结束后清理。

查看日志：
```bash
docker compose --env-file .env.test logs -f
```
