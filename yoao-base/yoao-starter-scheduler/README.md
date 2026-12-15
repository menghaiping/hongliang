# yoao-starter-scheduler 使用说明

yoao-starter-scheduler 提供项目内统一的动态定时任务能力。它只负责通用调度、cron 重新注册和任务处理器路由；任务配置的持久化、后台接口和启动加载由 yoao-plugin-system 的 sys_job 模块完成。

## 模块职责

- yoao-starter-scheduler：提供 ThreadPoolTaskScheduler、DynamicJobScheduler、JobHandler、JobHandlerRegistry。
- yoao-plugin-system：提供 sys_job 表、任务管理接口、启动时加载启用任务、动态修改 cron。
- 业务插件：实现 JobHandler，并保证 jobKey() 与后台任务配置里的 job_key 一致。

## 业务插件开发步骤

### 1. 确认插件依赖

业务插件需要依赖 yoao-starter-scheduler。示例：

    <dependency>
        <groupId>com.yoao</groupId>
        <artifactId>yoao-starter-scheduler</artifactId>
        <version>${project.version}</version>
    </dependency>

当前 yoao-plugin-customer 已经加入该依赖，可以直接开发业务任务。

### 2. 实现 JobHandler

在业务插件中新增一个 Spring Bean，实现 com.yoao.boot.scheduler.handler.JobHandler。示例：

    package com.yoao.plugin.customer.job;

    import com.yoao.boot.scheduler.handler.JobExecutionContext;
    import com.yoao.boot.scheduler.handler.JobHandler;
    import org.springframework.stereotype.Component;

    /**
     * 示例：客户数据同步任务。
     */
    @Component
    public class CustomerSyncJobHandler implements JobHandler {

        /**
         * 必须全局唯一，并与 sys_job.job_key 保持一致。
         */
        @Override
        public String jobKey() {
            return "customer.sync";
        }

        /**
         * 任务触发时执行的业务逻辑。
         */
        @Override
        public void execute(JobExecutionContext context) {
            String params = context.getParams();
            Long jobId = context.getJobId();

            // TODO 在这里编写业务逻辑。
            // params 建议使用 JSON 字符串，由后台任务配置传入。
        }
    }

### 3. 在后台配置任务

系统插件提供任务管理接口：

- GET /api/system/jobs：分页查询定时任务
- GET /api/system/jobs/handlers：查询当前应用中已注册的 JobHandler
- POST /api/system/jobs：新增任务
- PUT /api/system/jobs：修改任务
- PUT /api/system/jobs/cron：动态修改 cron
- PUT /api/system/jobs/status：启用或停用任务
- POST /api/system/jobs/run-once：立即执行一次
- POST /api/system/jobs/delete：删除任务

新增任务时核心字段如下：

    {
      "jobKey": "customer.sync",
      "jobName": "客户数据同步",
      "cronExpression": "0 */5 * * * ?",
      "params": "{\"limit\":100}",
      "status": 1,
      "allowConcurrent": 0,
      "remark": "每 5 分钟同步一次客户数据"
    }

字段说明：

- jobKey：任务处理器标识，必须等于某个 JobHandler#jobKey()。
- jobName：任务名称，用于后台展示。
- cronExpression：Spring cron 表达式，示例 0 */5 * * * ? 表示每 5 分钟执行一次。
- params：任务参数，建议使用 JSON 字符串。
- status：1 启用，0 停用。启用后会注册到运行时调度器。
- allowConcurrent：0 不允许同一任务并发执行，1 允许并发执行。
- remark：备注。

## 动态修改 cron 的生效机制

后台调用 PUT /api/system/jobs/cron 修改 cron 后，系统会：

1. 校验新的 cron 表达式。
2. 更新 sys_job.cron_expression。
3. 取消旧的 ScheduledFuture。
4. 使用新 cron 重新注册任务。

因此动态修改 cron 不需要重启服务。

## 任务启动加载

应用启动后，yoao-plugin-system 会读取 sys_job 中 status = 1 的任务并注册到调度器。

如果某个任务的 job_key 没有对应的 JobHandler，该任务会跳过注册并写入日志。此时需要确认：

- 业务插件是否已被宿主服务加载。
- JobHandler 是否被 @Component 标记。
- jobKey() 返回值是否与 sys_job.job_key 完全一致。

## 执行上下文

JobExecutionContext 提供以下信息：

- getJobId()：任务配置 ID。
- getJobKey()：任务处理器标识。
- getParams()：任务参数。
- getTriggerTime()：本次触发时间。

业务代码可以根据 params 做不同处理，例如解析 JSON 参数：

    @Override
    public void execute(JobExecutionContext context) {
        String params = context.getParams();
        // 使用项目已有 JSON 工具或 ObjectMapper 解析 params。
    }

## 并发控制

allowConcurrent = 0 时，同一个 jobId 如果上一次还没执行完，本次触发会被跳过。

这只能限制单个应用实例内的并发。如果应用是多实例部署，每个实例都会各自加载并执行同一条任务。多实例场景需要额外引入分布式锁，例如 Redis 锁、数据库锁，或者使用 Quartz/XXL-Job 这类集中式调度方案。

## 异常处理

业务 JobHandler#execute 抛出的异常会被调度服务捕获，并写入 sys_job.last_error_message。任务线程不会因为单次异常退出。

建议业务任务内部做到：

- 日志记录关键业务入参和处理结果。
- 对外部接口调用设置超时。
- 大任务分页或分批处理。
- 幂等处理，避免重复触发造成脏数据。

## 内置示例任务

系统插件内置了一个任务处理器：

    system.config-refresh

该任务会调用系统配置热刷新逻辑，刷新支持热更新的运行时配置。db/init.sql 中已经提供一条默认停用的示例任务配置，可以按需启用并修改 cron。

## 配置项

可以在应用配置中调整线程池参数：

    app:
      scheduler:
        pool-size: 8
        thread-name-prefix: yoao-job-
        wait-for-tasks-to-complete-on-shutdown: true
        await-termination-seconds: 30
        zone-id: Asia/Shanghai

配置说明：

- pool-size：调度线程池大小。
- thread-name-prefix：任务线程名前缀。
- wait-for-tasks-to-complete-on-shutdown：应用关闭时是否等待任务执行完成。
- await-termination-seconds：关闭时等待任务完成的秒数。
- zone-id：cron 触发使用的时区。

## 开发检查清单

开发一个新的业务定时任务时，建议按下面顺序检查：

1. 业务插件已经依赖 yoao-starter-scheduler。
2. 新增类实现 JobHandler。
3. 类上有 @Component，能被业务插件的 @ComponentScan 扫描到。
4. jobKey() 全局唯一。
5. 后台任务配置中的 job_key 与 jobKey() 完全一致。
6. cron 表达式合法。
7. 多实例部署时已经考虑分布式锁或幂等。
