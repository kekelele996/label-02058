# 校园后勤服务系统 - 部署说明文档

## 1. 环境要求

### 1.1 Docker部署（推荐）
- Docker 20.10+
- Docker Compose 2.0+
- 内存：4GB+
- 磁盘：10GB+

### 1.2 本地开发环境
- JDK 17
- Maven 3.8+
- Node.js 18+
- MySQL 8.0
- npm 9+ 或 yarn 1.22+

## 2. Docker Compose 一键部署

### 2.1 快速启动

```bash
# 克隆项目
git clone <repository-url>
cd campus-logistics

# 启动所有服务
docker-compose up --build -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f
```

### 2.2 服务访问地址

| 服务 | 地址 | 说明 |
|------|------|------|
| 前端管理后台 | http://localhost:8081 | Vue3前端应用 |
| 后端API | http://localhost:8080 | Spring Boot API |
| MySQL | localhost:3306 | 数据库服务 |

### 2.3 停止与清理

```bash
# 停止服务
docker-compose down

# 停止并删除数据卷（清除数据库数据）
docker-compose down -v

# 重新构建
docker-compose up --build -d
```

### 2.4 ARM架构支持（Mac M系列芯片）

项目镜像支持ARM和X86架构，可在Mac M系列芯片上运行：

```bash
# 验证镜像架构支持
docker pull --platform linux/arm64 mysql:8.0
docker pull --platform linux/arm64 eclipse-temurin:17-jre
docker pull --platform linux/arm64 nginx:alpine
```

## 3. 本地开发环境部署

### 3.1 数据库配置

```bash
# 登录MySQL
mysql -u root -p

# 创建数据库
CREATE DATABASE campus_logistics DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 创建用户（可选）
CREATE USER 'campus'@'localhost' IDENTIFIED BY 'campus123';
GRANT ALL PRIVILEGES ON campus_logistics.* TO 'campus'@'localhost';
FLUSH PRIVILEGES;

# 导入表结构和初始数据
USE campus_logistics;
SOURCE backend/src/main/resources/db/schema.sql;
```

### 3.2 后端配置与启动

1. 修改数据库配置 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/campus_logistics?useUnicode=true&characterEncoding=utf8mb4&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
```

2. 编译并启动：

```bash
cd backend
mvn clean package -DskipTests
java -jar target/campus-logistics-1.0.0.jar
```

后端服务运行在 http://localhost:8080

### 3.3 前端配置与启动

1. 安装依赖：

```bash
cd frontend-admin
npm install
```

2. 开发模式启动：

```bash
npm run dev
```

前端开发服务运行在 http://localhost:5173

3. 生产构建：

```bash
npm run build
```

构建产物在 `dist/` 目录

## 4. 生产环境部署

### 4.1 环境变量配置

后端支持通过环境变量覆盖配置：

| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| MYSQL_HOST | 数据库主机 | localhost |
| MYSQL_PORT | 数据库端口 | 3306 |
| MYSQL_DATABASE | 数据库名 | campus_logistics |
| MYSQL_USER | 数据库用户 | root |
| MYSQL_PASSWORD | 数据库密码 | root123 |
| JWT_SECRET | JWT密钥（生产环境必须修改） | campus-logistics-jwt-secret-key... |
| JWT_EXPIRATION | Token过期时间(ms) | 86400000 |

### 4.2 安全配置建议

生产环境部署时，务必修改JWT密钥：

```bash
# 方式1：通过环境变量设置
export JWT_SECRET="your-production-secret-key-at-least-64-characters-long"

# 方式2：在docker-compose.yml中设置
environment:
  JWT_SECRET: "your-production-secret-key-at-least-64-characters-long"
```

### 4.3 Nginx反向代理配置

```nginx
server {
    listen 80;
    server_name your-domain.com;

    # 前端静态资源
    location / {
        root /usr/share/nginx/html;
        index index.html;
        try_files $uri $uri/ /index.html;
    }

    # API代理
    location /api/ {
        proxy_pass http://backend:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

### 4.3 HTTPS配置（推荐）

生产环境建议配置HTTPS：

```nginx
server {
    listen 443 ssl;
    server_name your-domain.com;

    ssl_certificate /path/to/cert.pem;
    ssl_certificate_key /path/to/key.pem;

    # ... 其他配置同上
}

server {
    listen 80;
    server_name your-domain.com;
    return 301 https://$server_name$request_uri;
}
```

## 5. 数据库初始化

### 5.1 初始数据

系统启动时会自动初始化以下数据：

**角色数据：**
- 系统管理员 (ADMIN)
- 学生 (STUDENT)
- 教职工 (TEACHER)
- 维修人员 (REPAIR)
- 宿舍管理员 (DORM_ADMIN)
- 资产管理员 (ASSET_ADMIN)

**测试账号：**

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | 系统管理员 |
| student | 123456 | 学生 |
| teacher | 123456 | 教职工 |
| repair | 123456 | 维修人员 |
| dorm | 123456 | 宿舍管理员 |
| asset | 123456 | 资产管理员 |

### 5.2 数据备份

```bash
# 备份数据库
docker exec campus-mysql mysqldump -uroot -proot123 campus_logistics > backup.sql

# 恢复数据库
docker exec -i campus-mysql mysql -uroot -proot123 campus_logistics < backup.sql
```

## 6. 常见问题

### 6.1 端口冲突

如果端口被占用，修改 `docker-compose.yml` 中的端口映射：

```yaml
ports:
  - "8082:80"  # 将前端端口改为8082
```

### 6.2 数据库连接失败

1. 检查MySQL服务是否启动
2. 检查数据库用户名密码是否正确
3. 检查防火墙是否开放端口

### 6.3 前端API请求失败

1. 检查后端服务是否启动
2. 检查CORS配置是否正确
3. 检查API路径是否正确（所有API以 `/api` 开头）

### 6.4 Docker构建失败

```bash
# 清理Docker缓存
docker system prune -a

# 重新构建
docker-compose build --no-cache
docker-compose up -d
```

## 7. 监控与日志

### 7.1 查看日志

```bash
# 查看所有服务日志
docker-compose logs -f

# 查看特定服务日志
docker-compose logs -f backend
docker-compose logs -f frontend-admin
docker-compose logs -f mysql
```

### 7.2 健康检查

```bash
# 检查后端健康状态
curl http://localhost:8080/api/health

# 检查服务状态
docker-compose ps
```

## 8. 安全建议

1. 生产环境务必修改默认密码
2. 配置HTTPS加密传输
3. 定期备份数据库
4. 限制数据库远程访问
5. 配置防火墙规则
6. 定期更新依赖版本
