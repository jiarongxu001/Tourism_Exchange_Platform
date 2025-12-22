# 山海旅游交流平台 - 部署文档

## 环境要求

### 后端环境
- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+ (可选，用于缓存)

### 前端环境
- Node.js 16+
- npm 8+ 或 yarn 1.22+

---

## 一、数据库部署

### 1.1 安装 MySQL

```bash
# Ubuntu/Debian
sudo apt-get update
sudo apt-get install mysql-server

# CentOS/RHEL
sudo yum install mysql-server

# macOS (使用 Homebrew)
brew install mysql
```

### 1.2 创建数据库

```bash
# 登录 MySQL
mysql -u root -p

# 执行数据库脚本
source /path/to/database/schema.sql
```

或直接导入：

```bash
mysql -u root -p < database/schema.sql
```

### 1.3 创建数据库用户

```sql
CREATE USER 'tourism_user'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON shanhai_tourism.* TO 'tourism_user'@'localhost';
FLUSH PRIVILEGES;
```

---

## 二、后端部署

### 2.1 配置文件

编辑 `shanhai-tourism-backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/shanhai_tourism?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: tourism_user
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver

  # JWT配置
jwt:
  secret: your-secret-key-change-in-production
  expiration: 604800000  # 7天

# 服务端口
server:
  port: 8080
```

### 2.2 编译打包

```bash
cd shanhai-tourism-backend

# 使用 Maven 打包
mvn clean package -DskipTests

# 打包后的 jar 文件位于 target/ 目录
ls -lh target/*.jar
```

### 2.3 运行后端

#### 开发环境运行

```bash
# 方式1: 使用 Maven 直接运行
mvn spring-boot:run

# 方式2: 使用 IDE (IntelliJ IDEA, Eclipse)
# 直接运行 Application 主类
```

#### 生产环境运行

```bash
# 前台运行
java -jar target/shanhai-tourism-backend-1.0.0.jar

# 后台运行
nohup java -jar target/shanhai-tourism-backend-1.0.0.jar > app.log 2>&1 &

# 查看日志
tail -f app.log
```

### 2.4 使用 Systemd 管理 (推荐)

创建服务文件 `/etc/systemd/system/shanhai-tourism.service`：

```ini
[Unit]
Description=Shanhai Tourism Platform Backend
After=syslog.target network.target

[Service]
Type=simple
User=www-data
WorkingDirectory=/opt/shanhai-tourism
ExecStart=/usr/bin/java -jar /opt/shanhai-tourism/shanhai-tourism-backend-1.0.0.jar
SuccessExitStatus=143
StandardOutput=journal
StandardError=journal
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

启动服务：

```bash
sudo systemctl daemon-reload
sudo systemctl start shanhai-tourism
sudo systemctl enable shanhai-tourism
sudo systemctl status shanhai-tourism
```

---

## 三、前端部署

### 3.1 安装依赖

```bash
cd shanhai-tourism-frontend

# 使用 npm
npm install

# 或使用 yarn
yarn install
```

### 3.2 配置环境变量

创建 `.env.production` 文件：

```env
# API 基础地址
VITE_API_BASE_URL=http://your-domain.com:8080/api

# 网站标题
VITE_APP_TITLE=山海旅游交流平台
```

### 3.3 构建生产版本

```bash
# 使用 npm
npm run build

# 或使用 yarn
yarn build

# 构建产物在 dist/ 目录
ls -lh dist/
```

### 3.4 部署前端

#### 方式1: Nginx 部署

安装 Nginx：

```bash
# Ubuntu/Debian
sudo apt-get install nginx

# CentOS/RHEL
sudo yum install nginx
```

配置 Nginx (`/etc/nginx/sites-available/shanhai-tourism`):

```nginx
server {
    listen 80;
    server_name your-domain.com;
    root /var/www/shanhai-tourism;
    index index.html;

    # Gzip 压缩
    gzip on;
    gzip_types text/plain text/css application/json application/javascript text/xml application/xml application/xml+rss text/javascript;

    # 前端路由处理
    location / {
        try_files $uri $uri/ /index.html;
    }

    # API 代理
    location /api/ {
        proxy_pass http://localhost:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # 静态资源缓存
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|eot)$ {
        expires 1y;
        add_header Cache-Control "public, immutable";
    }
}
```

部署文件：

```bash
# 复制构建产物到网站目录
sudo mkdir -p /var/www/shanhai-tourism
sudo cp -r dist/* /var/www/shanhai-tourism/

# 设置权限
sudo chown -R www-data:www-data /var/www/shanhai-tourism

# 启用站点
sudo ln -s /etc/nginx/sites-available/shanhai-tourism /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl reload nginx
```

#### 方式2: Docker 部署

创建 `Dockerfile`:

```dockerfile
FROM nginx:alpine

COPY dist/ /usr/share/nginx/html/
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
```

构建和运行：

```bash
docker build -t shanhai-tourism-frontend .
docker run -d -p 80:80 shanhai-tourism-frontend
```

---

## 四、Docker Compose 一键部署

创建 `docker-compose.yml`:

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: shanhai-mysql
    environment:
      MYSQL_ROOT_PASSWORD: root_password
      MYSQL_DATABASE: shanhai_tourism
      MYSQL_USER: tourism_user
      MYSQL_PASSWORD: tourism_password
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
      - ./database/schema.sql:/docker-entrypoint-initdb.d/schema.sql

  backend:
    build: ./shanhai-tourism-backend
    container_name: shanhai-backend
    depends_on:
      - mysql
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/shanhai_tourism?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
      SPRING_DATASOURCE_USERNAME: tourism_user
      SPRING_DATASOURCE_PASSWORD: tourism_password
    ports:
      - "8080:8080"

  frontend:
    build: ./shanhai-tourism-frontend
    container_name: shanhai-frontend
    depends_on:
      - backend
    ports:
      - "80:80"

volumes:
  mysql_data:
```

启动所有服务：

```bash
docker-compose up -d
```

---

## 五、SSL/HTTPS 配置

使用 Let's Encrypt 免费 SSL 证书：

```bash
# 安装 Certbot
sudo apt-get install certbot python3-certbot-nginx

# 获取证书
sudo certbot --nginx -d your-domain.com

# 自动续期
sudo certbot renew --dry-run
```

Nginx 会自动配置 HTTPS，或手动配置：

```nginx
server {
    listen 443 ssl http2;
    server_name your-domain.com;

    ssl_certificate /etc/letsencrypt/live/your-domain.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/your-domain.com/privkey.pem;

    # SSL 配置
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers HIGH:!aNULL:!MD5;
    ssl_prefer_server_ciphers on;

    # ... 其他配置
}

# HTTP 重定向到 HTTPS
server {
    listen 80;
    server_name your-domain.com;
    return 301 https://$server_name$request_uri;
}
```

---

## 六、监控和日志

### 6.1 后端日志

日志配置在 `application.yml` 中：

```yaml
logging:
  level:
    root: INFO
    com.shanhai.tourism: DEBUG
  file:
    name: logs/application.log
    max-size: 10MB
    max-history: 30
```

### 6.2 Nginx 访问日志

```bash
# 实时查看访问日志
tail -f /var/log/nginx/access.log

# 查看错误日志
tail -f /var/log/nginx/error.log
```

### 6.3 MySQL 慢查询日志

```sql
SET GLOBAL slow_query_log = 'ON';
SET GLOBAL long_query_time = 2;
SET GLOBAL slow_query_log_file = '/var/log/mysql/slow-query.log';
```

---

## 七、性能优化建议

### 7.1 数据库优化

```sql
-- 添加必要的索引
ALTER TABLE tb_attraction ADD INDEX idx_category_city (category, city);
ALTER TABLE tb_post ADD INDEX idx_user_status (user_id, status);

-- 定期清理过期数据
DELETE FROM tb_browse_history WHERE browse_time < DATE_SUB(NOW(), INTERVAL 90 DAY);
```

### 7.2 应用层缓存

启用 Redis 缓存：

```yaml
spring:
  redis:
    host: localhost
    port: 6379
    password:
    database: 0
  cache:
    type: redis
```

### 7.3 前端优化

- 启用 Gzip 压缩
- 配置 CDN 加速
- 图片使用 WebP 格式
- 开启浏览器缓存

---

## 八、备份和恢复

### 8.1 数据库备份

```bash
# 定时备份脚本
#!/bin/bash
DATE=$(date +%Y%m%d_%H%M%S)
mysqldump -u tourism_user -p shanhai_tourism > backup_$DATE.sql
gzip backup_$DATE.sql

# 保留最近30天的备份
find /backup -name "backup_*.sql.gz" -mtime +30 -delete
```

### 8.2 恢复数据库

```bash
gunzip backup_20240101_120000.sql.gz
mysql -u tourism_user -p shanhai_tourism < backup_20240101_120000.sql
```

---

## 九、故障排查

### 常见问题

1. **后端启动失败**
   - 检查数据库连接配置
   - 查看端口是否被占用
   - 检查 JDK 版本是否正确

2. **前端无法访问 API**
   - 检查 API 地址配置
   - 检查 Nginx 代理配置
   - 检查后端是否正常运行

3. **数据库连接超时**
   - 检查 MySQL 最大连接数
   - 检查数据库连接池配置
   - 检查防火墙规则

---

## 十、安全建议

1. 修改所有默认密码
2. 配置防火墙规则
3. 定期更新系统和依赖
4. 开启 SQL 注入防护
5. 配置 CORS 白名单
6. 使用 HTTPS
7. 定期备份数据

---

## 联系方式

如有问题，请联系技术团队或查看项目 GitHub Issues。
