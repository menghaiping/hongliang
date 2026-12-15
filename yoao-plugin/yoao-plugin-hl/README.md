# yoao-plugin-customer

## 1. 目录说明

- `src/main/java/com/yoao/plugin/customer/controller`：接口层
- `src/main/java/com/yoao/plugin/customer/service`：业务层
- `src/main/java/com/yoao/plugin/customer/dto`：请求对象
- `src/main/java/com/yoao/plugin/customer/vo`：返回对象
- `src/main/java/com/yoao/plugin/customer/mapper`：数据访问层
- `src/main/java/com/yoao/plugin/customer/entity`：实体对象

## 2. 插件职责

`yoao-plugin-customer` 负责客户相关业务能力，当前主要包括：

- 客户管理
- 客户订阅管理
- 移动端客户登录与认证

插件通过以下类接入主服务：

- `CustomerPlugin`
- `CustomerPluginAutoConfiguration`
- `yoao-plugin.json`

## 3. 插件加载方式

插件由主服务在启动时自动加载，主服务只负责插件容器和通用基础设施，具体业务能力在插件中实现。

本地开发时，如果插件模块已经编译，主服务会优先从插件模块的 `target/classes` 加载。

## 4. 本地开发

编译：

```bash
mvn -pl yoao-plugin/yoao-plugin-customer -am -DskipTests compile
```

打包：

```bash
mvn -pl yoao-plugin/yoao-plugin-customer -am -DskipTests package
```

## 5. 开发接口示例

### 后台管理接口示例

```java
@RestController
@RequestMapping("/api/crm/customers")
@AuthSystem
public class CustomerController {

    @Autowired
    private CustomerDomainService customerDomainService;

    @GetMapping
    @PreAuthorize("hasAuthority('crm:customer:list')")
    @Operation(summary = "分页查询客户")
    public ApiResponse<PageResult<CustomerView>> page(@Valid CustomerPageRequest request) {
        return ApiResponse.ok(customerDomainService.pageCustomers(
            request.getPageNum(),
            request.getPageSize(),
            request.getName(),
            request.getGender(),
            request.getEducation()));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('crm:customer:create')")
    @OperationLog(module = "customer", action = "create")
    @Operation(summary = "新增客户")
    public ApiResponse<CustomerView> create(@Valid @RequestBody CustomerSaveRequest request) {
        return ApiResponse.ok(customerDomainService.create(request));
    }
}
```

### 移动端接口示例

```java
@RestController
@RequestMapping("/api/mobile/customer")
@AuthSystem
public class MobileCustomerController {

    @Autowired
    private MobileCustomerService mobileCustomerService;

    @GetMapping("/profile")
    @AuthSystem(system = AuthSystemType.MOBILE)
    @Operation(summary = "获取当前客户信息")
    public ApiResponse<MobileCustomerProfileView> profile() {
        return ApiResponse.ok(mobileCustomerService.getCurrentProfile());
    }
}
```

## 6. 常用注解用途

### `@RestController`

标记当前类为接口控制器，返回值默认按 JSON 输出。

### `@RequestMapping`

定义控制器的公共访问路径，例如 `"/api/crm/customers"`、`"/api/mobile/customer"`。

### `@AuthSystem`

启用请求签名拦截。

常见用途：

- 校验请求签名是否合法
- 校验时间戳是否过期
- 校验当前请求是否需要登录

如果某个接口需要放开部分校验，可以在方法上单独覆盖，例如：

```java
@AuthSystem(login = false, sign = false, timestamp = false)
```

这个写法常用于移动端登录、发送短信验证码这类登录前接口。

### `@PreAuthorize`

后台管理端权限控制注解。

例如：

```java
@PreAuthorize("hasAuthority('crm:customer:create')")
```

表示当前后台登录用户必须具备对应权限标识，才能访问该接口。

适用场景：

- admin 后台接口
- 基于菜单、按钮权限控制的接口

### `@AuthSystem(system = AuthSystemType.MOBILE)`

移动端权限控制注解。

表示当前接口需要移动端用户登录后才能访问，通常用于 C 端、App、小程序这类移动端接口。

适用场景：

- 获取当前移动端用户信息
- 修改个人资料
- 查询个人订单、订阅、收藏等仅本人可见的数据

可以简单理解为：

- `@PreAuthorize`：后台权限控制
- `@AuthSystem(system = AuthSystemType.MOBILE)`：移动端登录态控制

### `@GetMapping` / `@PostMapping` / `@PutMapping`

定义具体接口的 HTTP 方法和子路径。

### `@Operation`

给 Swagger/OpenAPI 文档增加接口说明，便于前后端联调和文档查看。

例如：

```java
@Operation(summary = "新增客户")
```

### `@OperationLog`

记录业务操作日志，通常用于新增、修改、删除、状态变更等动作。

例如：

```java
@OperationLog(module = "customer", action = "create")
```

含义是：

- `module`：业务模块
- `action`：操作动作

### `@Valid`

触发参数校验，通常配合请求对象上的校验注解一起使用，例如：

- `@NotBlank`
- `@NotNull`
- `@Size`

### `@RequestBody`

表示参数从请求体中读取，通常用于 `POST`、`PUT` 这类提交 JSON 数据的接口。

## 7. 开发建议

- 列表查询优先返回 `ApiResponse<PageResult<T>>`
- 新增、修改、删除接口统一返回 `ApiResponse<T>`
- 请求对象放在 `dto` 包
- 返回对象放在 `vo` 包
- controller 只做参数接收和结果返回，业务逻辑尽量放到 service
- 后台接口默认考虑 `@AuthSystem` 和 `@PreAuthorize`
- 移动端登录后接口默认考虑 `@AuthSystem` 和 `@AuthSystem(system = AuthSystemType.MOBILE)`
- 需要记录审计日志的写操作默认加上 `@OperationLog`