# 旅游交流平台 - 项目说明

## 项目简介

一个基于 Spring Boot + Vue3 的旅游交流平台，实现了完整的用户认证系统。

## 技术栈

### 后端
- Java 17
- Spring Boot 3.1.5
- Spring Security
- MyBatis
- MySQL 8.0
- JWT (JSON Web Token)
- BCrypt 密码加密

### 前端
- Vue 3
- Vue Router
- Pinia (状态管理)
- Element Plus
- Axios
- Vite

## 功能特性

### 用户认证模块
- ✅ 用户注册 (支持选择角色：游客/导游/管理员)
- ✅ 用户登录 (JWT Token 认证)
- ✅ 获取用户信息
- ✅ 密码 BCrypt 加密
- ✅ JWT Token 有效期 7 天
- ✅ 三种角色权限区分 (TOURIST/GUIDE/ADMIN)
- ✅ 登录状态持久化
- ✅ 路由守卫 (未登录自动跳转登录页)
- ✅ 自动登录 (基于本地存储的 Token)
- ✅ Token 过期自动跳转登录

## 快速开始

### 前置要求
- JDK 17+
- Maven 3.6+
- Node.js 16+
- MySQL 8.0+

### 数据库配置

1. 创建数据库并导入表结构：
```bash
mysql -u root -p < backend/src/main/resources/sql/schema.sql
```

2. 修改数据库连接配置（如需要）：
```yaml
# backend/src/main/resources/application.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/tourism_platform
    username: root
    password: root  # 修改为你的密码
```

### 后端启动

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动

### 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端服务将在 `http://localhost:3000` 启动

## 测试账号

系统已预置以下测试账号（密码均为 `123456`）：

| 用户名 | 角色 | 邮箱 |
|--------|------|------|
| admin | 管理员 | admin@tourism.com |
| guide1 | 导游 | guide1@tourism.com |
| tourist1 | 游客 | tourist1@tourism.com |

## API 接口

### 用户注册
- **接口**: `POST /api/user/register`
- **请求体**:
```json
{
  "username": "testuser",
  "password": "123456",
  "email": "test@example.com",
  "phone": "13800138000",
  "realName": "测试用户",
  "role": "TOURIST"
}
```

### 用户登录
- **接口**: `POST /api/user/login`
- **请求体**:
```json
{
  "username": "testuser",
  "password": "123456"
}
```

### 获取用户信息
- **接口**: `GET /api/user/info`
- **请求头**: `Authorization: Bearer {token}`
