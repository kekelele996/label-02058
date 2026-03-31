# 校园后勤服务系统

## How to Run

### 方式一：Docker Compose 一键启动（推荐）

```bash
# 克隆项目后，在根目录执行
docker-compose up --build -d

# 删除数据卷（清除所有数据）
docker-compose down -v

# 等待服务启动完成后访问
# 前端管理后台: http://localhost:8081
# 后端API: http://localhost:8080
```

### 方式二：本地开发环境启动

#### 1. 数据库初始化
```bash
# 创建数据库
mysql -u root -p
CREATE DATABASE campus_logistics DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campus_logistics;
SOURCE backend/src/main/resources/db/schema.sql;
```

#### 2. 启动后端服务
```bash
cd backend
# 修改 application.yml 中的数据库连接配置
mvn clean package -DskipTests
java -jar target/campus-logistics-1.0.0.jar
# 后端服务运行在 http://localhost:8080
```

#### 3. 启动前端服务
```bash
cd frontend-admin
npm install
npm run dev
# 前端服务运行在 http://localhost:5173
```

## Services

| 服务 | 端口 | 说明 |
|------|------|------|
| frontend-admin | 8081 | 管理后台前端 |
| backend | 8080 | 后端API服务 |
| mysql | 3306 | MySQL数据库 |

## 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 系统管理员 | admin | admin123 |
| 学生 | student | 123456 |
| 教职工 | teacher | 123456 |
| 维修人员 | repair | 123456 |
| 宿舍管理员 | dorm | 123456 |
| 资产管理员 | asset | 123456 |

## 题目内容

设计并开发一个适用于大学校园环境的校园后勤服务系统，采用前后端分离架构。后端技术栈要求使用Java语言，JDK版本必须为17，需结合Spring Boot框架构建RESTful API；前端需基于Vue3框架开发，集成Element-Plus组件库实现UI界面，同时使用Vue Router进行路由管理和Pinia进行状态管理。系统应满足以下核心功能模块：用户管理（区分学生、教职工、后勤管理员等不同角色权限）、报修服务（支持在线提交报修申请、进度查询、评价反馈）、宿舍管理（住宿信息查询、调宿申请、退宿办理）、资产管理（设备登记、借用归还、维护记录）、公告通知（后勤通知发布与查看）以及数据统计分析（报修趋势、服务满意度等可视化展示）。需确保系统具有良好的可扩展性、安全性（实现用户认证与授权）、易用性和响应性能，同时提供完整的数据库设计、API文档、部署说明和用户操作手册。

## 项目介绍

校园后勤服务系统是一个面向大学校园的综合后勤管理平台，采用前后端分离架构设计。

### 技术架构
- 后端：Spring Boot 3.2 + MyBatis-Plus + Spring Security + JWT
- 前端：Vue 3 + Element Plus + Pinia + Vue Router + ECharts
- 数据库：MySQL 8.0

### 核心功能
1. **用户管理**：支持学生、教职工、维修人员、宿舍管理员、资产管理员、系统管理员等多角色
2. **报修服务**：在线提交报修、进度跟踪、评价反馈
3. **宿舍管理**：住宿信息查询、调宿申请、退宿办理
4. **资产管理**：设备登记、借用归还、维护记录
5. **公告通知**：后勤通知发布与查看
6. **数据统计**：报修趋势、满意度等可视化分析

### 权限设计
系统采用统一前端 + 角色权限控制的设计模式：
- 所有角色使用同一前端应用（frontend-admin）
- 通过角色权限动态控制菜单显示和操作按钮
- 后端API同样进行角色权限校验，确保安全性

### 项目结构
```
campus-logistics/
├── backend/                 # 后端Spring Boot项目
├── frontend-admin/          # 前端Vue3管理后台
├── docs/                    # 项目文档
├── docker-compose.yml       # Docker编排文件
└── README.md
```

### 项目文档
- [系统设计文档](docs/project_design.md) - 架构设计、ER图、接口清单、UI规范
- [API接口文档](docs/api_documentation.md) - 完整的RESTful API说明
- [数据库设计文档](docs/database_design.md) - 表结构、字段说明、关系设计
- [用户操作手册](docs/user_manual.md) - 各角色功能操作指南
- [部署说明文档](docs/deployment.md) - Docker部署、本地开发、生产环境配置
