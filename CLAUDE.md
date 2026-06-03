# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

Flora Admin 是基于 Spring Boot 3 + Vue 3 的前后端分离后台管理系统，采用分层架构设计。

## 常用命令

### 后端 (Java/Maven)

```bash
# 构建整个项目
mvn clean install

# 启动后端服务 (在 flora-starter 目录)
cd flora-starter
mvn spring-boot:run

# 跳过测试构建
mvn clean install -DskipTests
```

### 前端 (Vue/Vite)

```bash
# 安装依赖
cd flora-ui
npm install

# 开发模式启动
npm run dev

# 生产构建
npm run build
```

## 架构结构

### 后端分层架构

```
flora-admin
├── flora-common        # 公共基础：实体基类、统一响应封装、异常处理、工具类
├── flora-infra         # 基础设施：数据库、Redis、OSS、短信、支付、推送等
├── flora-core          # 业务核心：
│   ├── flora-system    # 系统管理（用户、角色、菜单、部门、字典等）
│   ├── flora-auth      # 认证授权（登录策略工厂模式）
│   ├── flora-biz       # 自定义业务模块
│   ├── flora-file      # 文件管理
│   ├── flora-gen       # 代码生成
│   └── flora-message   # 消息中心（公告、聊天）
├── flora-api           # 接口层：admin-api、app-api、web-api
├── flora-job           # 定时任务 (Quartz)
└── flora-starter       # 启动入口
```

### 前端结构 (flora-ui)

- `src/api` - API 接口定义
- `src/views` - 页面组件（按功能模块组织）
- `src/stores` - Pinia 状态管理
- `src/router` - 路由配置
- `src/components` - 公共组件

### 移动端 (flora-uniapp)

基于 UniApp 的跨平台小程序，使用 uView Plus 组件库。

## 关键约定

### 包名规则

- 系统核心功能：`com.flora.system.*`
- 自定义业务：`com.flora.biz.*`
- 公共模块：`com.flora.common.*`

**注意：** 新增业务模块应放在 `flora-core/flora-biz` 下，包名使用 `com.flora.biz`，不要放在 `flora-system` 中。

### 统一返回格式

所有接口使用 `Result<T>` 封装返回结果：
```java
return Result.ok(data);        // 成功
return Result.fail("错误信息"); // 失败
```

分页查询使用 `PageResult`：
```java
return Result.ok(PageResult.of(page));
```

### 权限控制

使用 Sa-Token 注解进行权限校验：
```java
@SaCheckPermission("system:user:add")
```

### 操作日志

使用 `@Log` 注解自动记录操作日志：
```java
@Log(title = "用户管理", businessType = BusinessType.INSERT)
```

### 登录策略

采用策略工厂模式，在 `flora-core/flora-auth/strategy` 下扩展新的登录方式。

## 数据库

- 数据库名：flora-system
- SQL 脚本位置：`sql/flora-system.sql`
- 配置文件：`flora-starter/src/main/resources/application-dev.yml`
- ORM：MyBatis-Plus，实体类使用 `@TableName` 注解
- 逻辑删除：使用 `deleted` 字段（1=已删除，0=未删除）

## 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 7.0+
- Node.js 18+
