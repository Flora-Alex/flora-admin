# Flora Admin

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.2-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Vue](https://img.shields.io/badge/Vue-3.4%2B-4FC08D?style=flat-square&logo=vuedotjs&logoColor=white)
![Naive UI](https://img.shields.io/badge/Naive%20UI-2.37%2B-18A058?style=flat-square)
[![License](https://img.shields.io/badge/License-MIT-blue?style=flat-square)](LICENSE)

Spring Boot 3 多模块分层后端 + Vue 3 / Naive UI 管理后台 + UniApp 即时通讯小程序。内置 RBAC 权限、WebSocket 私聊与群聊、Quartz 调度和代码生成器，文件存储、短信、支付和推送通过策略工厂接入，可按需替换。

[快速开始](#快速开始) · [架构与目录](#架构与目录) · [功能矩阵](#功能矩阵) · [扩展开发](#扩展开发) · [部署](#部署)

## 快速开始

### 环境要求

JDK 17+、Maven 3.8+、MySQL 8.0+、Redis 7.0+、Node.js 18+。运行小程序另需 HBuilderX 和微信开发者工具。

### 启动后端

**1. 克隆项目**

```bash
git clone https://github.com/Flora-Alex/flora-admin.git
cd flora-admin
```

**2. 初始化数据库**

在 MySQL 客户端中建库。库名带连字符，SQL 语句里必须加反引号：

```sql
CREATE DATABASE `flora-system` DEFAULT CHARACTER SET utf8mb4;
```

回到终端导入脚本（命令行参数中的库名不加反引号）：

```bash
mysql -u root -p --default-character-set=utf8mb4 flora-system < sql/flora-system.sql
```

脚本会先删除同名表再重建，不要在已有数据的库上执行。

**3. 修改配置**

编辑 `flora-starter/src/main/resources/application-dev.yml`，填写本机的 MySQL 和 Redis 信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/flora-system?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8
    username: root
    password: your_password
  data:
    redis:
      host: localhost
      port: 6379
      password:
      database: 6
```

**4. 编译并启动**

```bash
mvn clean install -DskipTests
cd flora-starter
mvn spring-boot:run
```

后端运行在 `http://localhost:8080`，接口统一使用 `/api` 前缀。

### 启动前端

```bash
cd flora-ui
npm install
npm run dev
```

打开 `http://localhost:3000`，开发服务器会把 `/api`、`/ws` 和 `/druid` 代理到 8080 端口。

### 登录验证

| 账号 | 密码 | 角色 |
|---|---|---|
| `admin` | `admin123` | 超级管理员 |

数据库脚本附带演示数据和示例配置。首次登录后，请修改管理员密码，并在「系统管理 → 系统配置」中把短信、邮件、存储、支付、推送、微信和安全密钥等参数换成自己的。

### 运行小程序

```bash
cd flora-uniapp
npm install
```

1. 用 HBuilderX 打开 `flora-uniapp`，在 `manifest.json` 中填写自己的微信小程序 AppID；
2. 后端不在本机时，同时修改 `flora-uniapp/utils/request.js` 和 `flora-uniapp/utils/crypto.js` 中的 `BASE_URL`，默认均为 `http://localhost:8080`；
3. 选择「运行到小程序模拟器 → 微信开发者工具」。

小程序支持微信登录和短信验证码登录，不支持账号密码登录。微信登录需要在系统配置中填写小程序的 AppID 和 AppSecret。

在本地测试短信登录、又没有可用的短信服务凭证时，确保「系统配置 → 短信配置」中的 AccessKeyId 和 AccessKeySecret 留空，验证码就会打印在后端日志中。

## 架构与目录

```text
flora-admin
├── flora-common      # 统一响应、异常处理、实体基类、工具类
├── flora-infra       # 基础设施：对接中间件和第三方服务
│   ├── flora-db          # MyBatis-Plus、Druid、数据权限拦截器
│   ├── flora-redis       # Redis 与 Sa-Token 会话存储
│   ├── flora-crypto      # 请求解密与响应加密（RSA + AES）
│   ├── flora-websocket   # WebSocket 容器与握手鉴权
│   ├── flora-oss         # 文件存储
│   ├── flora-sms         # 短信
│   ├── flora-mail        # 邮件
│   ├── flora-pay         # 支付
│   ├── flora-push        # 消息推送
│   ├── flora-social      # 第三方登录
│   └── flora-wechat      # 微信小程序与公众号
├── flora-core        # 业务核心
│   ├── flora-system      # 用户、角色、菜单、部门、字典、系统配置、日志
│   ├── flora-auth        # 登录策略
│   ├── flora-message     # 公告、私聊、群聊
│   ├── flora-file        # 文件管理
│   ├── flora-gen         # 代码生成器（Velocity 模板）
│   └── flora-biz         # 自定义业务，附学生管理示例
├── flora-api         # 接口层
│   ├── flora-admin-api   # 管理后台接口、WebSocket 端点
│   ├── flora-app-api     # 小程序接口
│   └── flora-web-api     # PC 前台接口
├── flora-job         # Quartz 定时任务
├── flora-starter     # 启动类与配置文件，打包入口
├── flora-ui          # 管理后台前端（Vue 3 + TypeScript + Vite）
├── flora-uniapp      # 即时通讯小程序（UniApp + uView Plus）
└── sql               # 建表与初始化脚本
```

请求从 `flora-api` 进入，调用 `flora-core` 完成业务，再由 `flora-infra` 访问外部服务；`flora-starter` 负责聚合启动。`flora-sms`、`flora-pay`、`flora-push`、`flora-social` 和 `flora-wechat` 需要读取数据库中的系统配置，因此依赖 `flora-system`，新增模块时注意避免循环依赖。

| 端 | 主要技术 |
|---|---|
| 后端 | Spring Boot 3.2.2、MyBatis-Plus 3.5.5、Sa-Token 1.37.0、Druid 1.2.23、Quartz、EasyExcel 3.3.3、Hutool 5.8.25 |
| 管理后台 | Vue 3、Vite 5、TypeScript 5、Naive UI、Pinia、ECharts 6、xterm.js 6 |
| 小程序 | UniApp、uView Plus 3.3.36 |

## 功能矩阵

| 模块 | 功能 |
|---|---|
| 系统管理 | 用户、角色、菜单、字典、分组系统配置 |
| 组织管理 | 部门树、岗位 |
| 权限 | 菜单与按钮级 RBAC、角色数据权限 |
| 系统监控 | 在线用户与强制下线、定时任务、服务器状态、Redis 缓存、接口访问日志、服务器管理与 Web SSH 终端 |
| 日志 | 登录日志、操作日志 |
| 消息中心 | 系统公告、WebSocket 私聊与群聊、聊天黑名单 |
| 文件 | 分组管理、上传、预览、下载 |
| 代码生成 | 导入数据表，预览并生成实体、Mapper、Service、Controller、Vue 页面和菜单 SQL |
| 安全 | 图片 / 滑块 / 短信验证码、登录失败锁定、接口加解密（RSA + AES-GCM）、防重复提交、演示模式 |

可替换的第三方服务：

| 能力 | 已实现 | 切换方式 |
|---|---|---|
| 文件存储 | 本地、MinIO、阿里云 OSS、腾讯云 COS、RustFS | 系统配置 |
| 短信 | 阿里云、腾讯云、七牛云；密钥留空时打印到控制台 | 系统配置 |
| 推送 | 钉钉、飞书、企业微信（Webhook） | 发送公告时选择渠道 |
| 支付 | 微信支付、支付宝（仅下单） | 调用时指定类型 |
| 第三方登录 | 微信公众号、微信小程序 | 调用时指定平台 |

支付模块目前只封装了下单接口，可在系统配置中创建测试订单，支付回调和订单业务需要自行实现。支付宝登录和 Apple 登录只有接口占位，尚未实现。

## 扩展开发

### 新增业务模块

自定义业务放在 `flora-core/flora-biz` 下，包名使用 `com.flora.biz`，不要写进 `flora-system`。可以参考其中的 `Student` 示例，或在后台「代码生成」中导入数据表后生成初始代码。

### 权限与操作日志

```java
@PostMapping
@SaCheckPermission("sys:user:add")
@Log(title = "用户管理", businessType = BusinessType.INSERT)
public Result<Void> create(@RequestBody UserRequest request) {
    // ...
    return Result.ok();
}
```

- `@SaCheckPermission`：校验权限标识，需要与菜单管理中配置的标识一致。
- `@Log`：通过切面记录操作日志，默认保存请求参数和响应；涉及敏感数据时，把 `isSaveRequestData` 或 `isSaveResponseData` 设为 `false`。`BusinessType` 是 `@Log` 的内部枚举，从 `com.flora.system.annotation.Log.BusinessType` 导入。
- `@RepeatSubmit`：防止重复提交，默认间隔 3 秒。
- `@DataScope`：标注在 Mapper 方法上，按角色的数据范围过滤查询结果。

### 新增登录方式

先在 `LoginType` 枚举中增加类型，再在 `flora-auth` 的 `strategy` 包中实现 `LoginStrategy`。`LoginStrategyFactory` 会自动注册所有实现：

```java
@Service
@RequiredArgsConstructor
public class CustomLoginStrategy implements LoginStrategy {

    private final LoginHelper loginHelper;

    @Override
    public LoginType getType() {
        return LoginType.CUSTOM; // 需先在枚举中添加
    }

    @Override
    public ClientType[] supportedClients() {
        return new ClientType[]{ClientType.WEB}; // 返回 null 表示不限制客户端
    }

    @Override
    public LoginResult login(LoginRequest request) {
        SysUser user = findUser(request); // 自行实现身份校验
        return loginHelper.doLogin(user);
    }
}
```

### 新增第三方服务

| 能力 | 实现接口 | 注册方式 |
|---|---|---|
| 短信 | `SmsService` | 声明为 Spring Bean，自动注册 |
| 支付 | `PayService` | 声明为 Spring Bean，自动注册 |
| 第三方登录 | `SocialLoginService` | 声明为 Spring Bean，自动注册 |
| 文件存储 | `FileStorage` | 在 `FileStorageFactory` 中增加分支 |
| 推送 | `PushService` | 在 `PushServiceFactory` 中增加分支 |

系统公告的推送没有经过 `PushServiceFactory`，而是由 `WebhookPushService` 直接发送。要让公告支持新渠道，还需修改 `WebhookSender` 和 `NoticeSendServiceImpl`。

需要在后台切换的服务，还要在 `flora-ui/src/views/system/config/index.vue` 中补充对应选项。

## 部署

前端构建产物会直接输出到 `flora-starter/src/main/resources/static`，随后端打成一个 jar：

```bash
cd flora-ui && npm install && npm run build && cd ..
mvn clean package -DskipTests
java -jar flora-starter/target/flora-starter-1.0.0.jar --spring.profiles.active=prod
```

上线前检查 `application-prod.yml`：

- 把 MySQL 和 Redis 的地址、账号、密码换成自己的；
- 修改 Druid 监控页的账号密码，或关闭 `stat-view-servlet`；
- `flora.demo-mode` 默认为 `true`，会拦截大部分新增、修改和删除操作，正式使用时改为 `false`。

<details>
<summary>更新日志</summary>

**v1.0.0（2026-02-08）**

- 后端重构为 common / infra / core / api 分层结构
- 新增 UniApp 小程序、群聊和代码生成器
- 新增多种登录策略，存储、短信、支付和推送改为策略工厂

**v0.9.0（2026-01-25）**

- 新增字典、系统配置、部门、岗位和即时通讯

**v0.8.0（2026-01-20）**

- 完成项目基础框架、Sa-Token 认证和用户、角色、菜单权限

</details>

## 许可证

[MIT License](LICENSE)
