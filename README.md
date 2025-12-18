# 山海旅游交流平台 (Shanhai Tourism Platform)

## 项目简介

山海旅游交流平台是一个基于 **SpringBoot 3 + Vue 3** 的前后端分离旅游交流平台，旨在为用户提供景点信息浏览、社区交流、个性化推荐等功能。

## 技术栈

### 后端技术栈

- **框架**: Spring Boot 3.2.0
- **数据库**: MySQL 8.0
- **缓存**: Redis
- **ORM**: MyBatis-Plus 3.5.5
- **连接池**: Druid
- **安全认证**: Spring Security + JWT
- **API文档**: Knife4j (Swagger 3)
- **工具类**: Hutool
- **开发工具**: Lombok

### 前端技术栈

- **框架**: Vue 3
- **构建工具**: Vite 5
- **UI组件**: Element Plus
- **状态管理**: Pinia
- **HTTP客户端**: Axios
- **路由**: Vue Router 4

## 项目结构

```
Tourism_Exchange_Platform/
├── shanhai-tourism-backend/          # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/shanhai/tourism/
│   │   │   │   ├── common/           # 公共模块
│   │   │   │   │   ├── constant/     # 常量
│   │   │   │   │   ├── entity/       # 基础实体
│   │   │   │   │   ├── exception/    # 异常处理
│   │   │   │   │   └── result/       # 统一响应
│   │   │   │   ├── config/           # 配置类
│   │   │   │   ├── auth/             # 认证模块
│   │   │   │   ├── attraction/       # 景点管理模块
│   │   │   │   ├── community/        # 社区交流模块
│   │   │   │   ├── recommend/        # 推荐模块
│   │   │   │   └── collection/       # 收藏与历史模块
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       ├── application-dev.yml
│   │   │       └── application-prod.yml
│   │   └── test/
│   └── pom.xml
│
├── shanhai-tourism-frontend/         # 前端项目
│   ├── public/
│   ├── src/
│   │   ├── api/                      # API接口
│   │   ├── assets/                   # 静态资源
│   │   ├── components/               # 公共组件
│   │   ├── router/                   # 路由配置
│   │   ├── store/                    # 状态管理
│   │   ├── styles/                   # 样式文件
│   │   ├── utils/                    # 工具函数
│   │   ├── views/                    # 页面视图
│   │   ├── App.vue
│   │   └── main.js
│   ├── index.html
│   ├── vite.config.js
│   └── package.json
│
├── database/                         # 数据库脚本
│   └── schema.sql
│
└── docs/                             # 项目文档
    └── architecture.md
```

## 核心功能模块

### 1. 用户认证模块
- 支持三种角色：平台管理员、景区负责人、普通用户
- 用户注册、登录、个人信息管理
- 基于JWT的身份认证
- 角色权限控制

### 2. 景点管理模块
- 景点信息发布与管理
- 景点搜索与筛选
- 景点详情展示
- 景点评分与评论

### 3. 社区交流模块
- 发布游记、攻略、问答
- 帖子评论与回复
- 点赞与收藏
- 热门帖子推荐

### 4. 个性化推荐模块
- 基于用户浏览历史的推荐
- 基于用户偏好的推荐
- 热门景点推荐
- 相似景点推荐

### 5. 收藏与历史记录模块
- 景点收藏
- 帖子收藏
- 浏览历史记录
- 收藏夹管理

## 快速开始

### 环境要求

- JDK 17+
- MySQL 8.0+
- Redis 5.0+
- Node.js 18+
- Maven 3.6+

### 后端启动

1. 创建数据库并导入初始化脚本：

```bash
mysql -u root -p < database/schema.sql
```

2. 修改配置文件 `application-dev.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/shanhai_tourism
    username: your_username
    password: your_password
  data:
    redis:
      host: localhost
      port: 6379
```

3. 启动后端服务：

```bash
cd shanhai-tourism-backend
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动。

API文档地址：`http://localhost:8080/doc.html`

### 前端启动

1. 安装依赖：

```bash
cd shanhai-tourism-frontend
npm install
```

2. 启动开发服务器：

```bash
npm run dev
```

前端应用将在 `http://localhost:3000` 启动。

3. 构建生产版本：

```bash
npm run build
```

## API文档

启动后端服务后，访问 Knife4j API 文档：
- 开发环境：http://localhost:8080/doc.html

## 数据库设计

详细的数据库设计请查看 `database/schema.sql` 文件。

主要数据表：
- `tb_user` - 用户表
- `tb_role` - 角色表
- `tb_attraction` - 景点表
- `tb_post` - 社区帖子表
- `tb_comment` - 评论表
- `tb_like` - 点赞表
- `tb_collection` - 收藏表
- `tb_browse_history` - 浏览历史表
- `tb_user_preference` - 用户偏好表
- `tb_recommendation` - 推荐记录表

## 开发规范

### 后端开发规范

1. 遵循 RESTful API 设计规范
2. 使用统一的响应格式 `Result<T>`
3. 使用业务异常 `BusinessException` 处理业务错误
4. 所有实体类继承 `BaseEntity`
5. 使用 MyBatis-Plus 进行数据库操作
6. 使用 Swagger 注解编写 API 文档

### 前端开发规范

1. 使用 Vue 3 Composition API
2. 组件命名使用 PascalCase
3. 使用 Pinia 进行状态管理
4. 统一使用 Axios 进行 HTTP 请求
5. 路由懒加载优化性能

## 默认账号

系统初始化后会创建一个管理员账号：

- 用户名: `admin`
- 密码: `admin123`

## 贡献指南

欢迎贡献代码！请遵循以下步骤：

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建 Pull Request

## 许可证

本项目采用 Apache 2.0 许可证。

## 联系方式

- 项目地址：https://github.com/your-org/shanhai-tourism
- 问题反馈：https://github.com/your-org/shanhai-tourism/issues

## 更新日志

### v1.0.0 (2024-12-18)

- 初始版本发布
- 完成基础框架搭建
- 实现核心模块基础功能