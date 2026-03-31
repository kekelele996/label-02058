# 校园后勤服务系统 - 设计文档

## 1. 系统架构

```mermaid
flowchart TD
    subgraph Frontend["前端层 (Vue3 + Element-Plus)"]
        A[用户界面] --> B[Vue Router 路由管理]
        B --> C[Pinia 状态管理]
        C --> D[Axios HTTP 客户端]
    end
    
    subgraph Backend["后端层 (Spring Boot)"]
        E[Controller 控制层] --> F[Service 业务层]
        F --> G[Mapper 数据访问层]
        G --> H[Entity 实体层]
    end
    
    subgraph Database["数据层"]
        I[(MySQL 数据库)]
    end
    
    subgraph Security["安全层"]
        J[JWT 认证]
        K[RBAC 权限控制]
    end
    
    D --> |RESTful API| E
    H --> I
    E --> J
    J --> K
```

## 2. ER 图

```mermaid
erDiagram
    USER ||--o{ REPAIR_ORDER : creates
    USER ||--o{ DORM_APPLICATION : submits
    USER ||--o{ ASSET_BORROW : borrows
    USER }|--|| ROLE : has
    USER }o--o| DORM_ROOM : lives_in
    
    REPAIR_ORDER ||--o{ REPAIR_FEEDBACK : has
    REPAIR_ORDER }|--|| REPAIR_TYPE : belongs_to
    
    DORM_BUILDING ||--|{ DORM_ROOM : contains
    DORM_ROOM ||--o{ DORM_APPLICATION : involves
    
    ASSET ||--o{ ASSET_BORROW : borrowed
    ASSET ||--o{ ASSET_MAINTENANCE : maintained
    ASSET }|--|| ASSET_CATEGORY : belongs_to
    
    ANNOUNCEMENT ||--|| USER : published_by
    
    USER {
        bigint id PK
        varchar username
        varchar password
        varchar real_name
        varchar phone
        varchar email
        varchar student_no
        int role_id FK
        bigint dorm_room_id FK
        int status
        datetime create_time
        datetime update_time
    }
    
    ROLE {
        int id PK
        varchar role_name
        varchar role_code
        varchar description
    }
    
    REPAIR_ORDER {
        bigint id PK
        bigint user_id FK
        int repair_type_id FK
        varchar title
        text description
        varchar location
        varchar images
        int status
        bigint handler_id FK
        datetime create_time
        datetime handle_time
        datetime complete_time
    }
    
    REPAIR_TYPE {
        int id PK
        varchar type_name
        varchar description
    }
    
    REPAIR_FEEDBACK {
        bigint id PK
        bigint order_id FK
        bigint user_id FK
        int rating
        text content
        datetime create_time
    }
    
    DORM_BUILDING {
        int id PK
        varchar building_name
        varchar building_code
        int floor_count
        varchar description
    }
    
    DORM_ROOM {
        bigint id PK
        int building_id FK
        varchar room_no
        int floor
        int capacity
        int current_count
        int status
    }
    
    DORM_APPLICATION {
        bigint id PK
        bigint user_id FK
        int type
        bigint from_room_id FK
        bigint to_room_id FK
        text reason
        int status
        bigint handler_id FK
        datetime create_time
        datetime handle_time
    }
    
    ASSET {
        bigint id PK
        varchar asset_code
        varchar asset_name
        int category_id FK
        varchar specification
        varchar location
        int status
        decimal purchase_price
        date purchase_date
        datetime create_time
    }
    
    ASSET_CATEGORY {
        int id PK
        varchar category_name
        varchar description
    }
    
    ASSET_BORROW {
        bigint id PK
        bigint asset_id FK
        bigint user_id FK
        datetime borrow_time
        datetime expected_return_time
        datetime actual_return_time
        int status
        text remark
    }
    
    ASSET_MAINTENANCE {
        bigint id PK
        bigint asset_id FK
        bigint handler_id FK
        text description
        decimal cost
        datetime maintenance_time
        datetime complete_time
    }
    
    ANNOUNCEMENT {
        bigint id PK
        varchar title
        text content
        int type
        bigint publisher_id FK
        int status
        int is_top
        datetime publish_time
        datetime create_time
    }
```

## 3. 接口清单

### 3.1 认证模块 (AuthController)
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /api/auth/login | 用户登录 |
| POST | /api/auth/logout | 用户登出 |
| GET | /api/auth/info | 获取当前用户信息 |
| PUT | /api/auth/password | 修改密码 |

### 3.2 用户管理 (UserController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/users | 分页查询用户列表 |
| GET | /api/users/{id} | 获取用户详情 |
| POST | /api/users | 新增用户 |
| PUT | /api/users/{id} | 更新用户信息 |
| DELETE | /api/users/{id} | 删除用户 |
| PUT | /api/users/{id}/status | 更新用户状态 |
| PUT | /api/users/{id}/reset-password | 重置用户密码 |

### 3.3 报修服务 (RepairController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/repairs | 分页查询报修列表 |
| GET | /api/repairs/{id} | 获取报修详情 |
| POST | /api/repairs | 提交报修申请 |
| PUT | /api/repairs/{id}/assign | 分配维修人员 |
| PUT | /api/repairs/{id}/complete | 完成维修 |
| POST | /api/repairs/{id}/feedback | 提交评价反馈 |
| GET | /api/repairs/types | 获取报修类型列表 |
| GET | /api/repairs/statistics | 获取报修统计数据 |

### 3.4 宿舍管理 (DormController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/dorms/buildings | 获取宿舍楼列表 |
| GET | /api/dorms/rooms | 分页查询房间列表 |
| GET | /api/dorms/rooms/{id} | 获取房间详情 |
| POST | /api/dorms/rooms | 新增房间 |
| PUT | /api/dorms/rooms/{id} | 更新房间信息 |
| GET | /api/dorms/applications | 分页查询申请列表 |
| POST | /api/dorms/applications | 提交宿舍申请 |
| PUT | /api/dorms/applications/{id}/approve | 审批申请 |
| GET | /api/dorms/my-info | 获取我的住宿信息 |

### 3.5 资产管理 (AssetController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/assets | 分页查询资产列表 |
| GET | /api/assets/{id} | 获取资产详情 |
| POST | /api/assets | 新增资产 |
| PUT | /api/assets/{id} | 更新资产信息 |
| DELETE | /api/assets/{id} | 删除资产 |
| GET | /api/assets/categories | 获取资产分类列表 |
| GET | /api/assets/borrows | 分页查询借用记录 |
| POST | /api/assets/borrows | 申请借用 |
| PUT | /api/assets/borrows/{id}/return | 归还资产 |
| GET | /api/assets/maintenances | 分页查询维护记录 |
| POST | /api/assets/maintenances | 新增维护记录 |

### 3.6 公告通知 (AnnouncementController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/announcements | 分页查询公告列表 |
| GET | /api/announcements/{id} | 获取公告详情 |
| POST | /api/announcements | 发布公告 |
| PUT | /api/announcements/{id} | 更新公告 |
| DELETE | /api/announcements/{id} | 删除公告 |
| PUT | /api/announcements/{id}/publish | 发布/下架公告 |
| PUT | /api/announcements/{id}/top | 置顶/取消置顶 |

### 3.7 统计分析 (StatisticsController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/statistics/dashboard | 获取仪表盘数据 |
| GET | /api/statistics/repair-trend | 获取报修趋势 |
| GET | /api/statistics/satisfaction | 获取满意度统计 |
| GET | /api/statistics/asset-usage | 获取资产使用统计 |
| GET | /api/statistics/dorm-occupancy | 获取宿舍入住率 |

## 4. UI/UX 规范

### 4.1 色彩规范
| 用途 | 色值 | 说明 |
|------|------|------|
| 主背景色 | #F2F7F6 | 灰调薄荷，干净清爽 |
| 卡片面板 | #FFFFFF | 纯白基底 |
| 主功能色 | #7FB8B0 | 薄荷绿，清新专业 |
| 成功色 | #A1C4A3 | 柔和绿色 |
| 警示色 | #D47C79 | 低饱和红 |
| 文本主色 | #2E3634 | 深灰色 |
| 文本次色 | #757E7B | 中性灰 |
| 边框分割 | #DCE4E2 | 极简分割 |

### 4.2 字体规范
- 主标题：18px, font-weight: 600
- 副标题：16px, font-weight: 500
- 正文：14px, font-weight: 400
- 辅助文字：12px, font-weight: 400
- 字体族：'PingFang SC', 'Microsoft YaHei', sans-serif

### 4.3 间距规范
- 页面边距：24px
- 卡片内边距：20px
- 元素间距：16px
- 紧凑间距：8px

### 4.4 圆角规范
- 卡片圆角：8px
- 按钮圆角：4px
- 输入框圆角：4px
- 标签圆角：2px

### 4.5 阴影规范
- 卡片阴影：0 2px 12px rgba(0, 0, 0, 0.06)
- 悬浮阴影：0 4px 16px rgba(0, 0, 0, 0.1)

### 4.6 按钮交互
- 常态：背景色 #7FB8B0
- 悬浮：背景色 #6AA8A0 (明度-10%)
- 点击：背景色 #5A9890 (明度-20%)
- 禁用：背景色 #C5D8D5, 文字色 #A0B0AD

## 5. 技术选型

### 5.1 后端技术栈
- JDK 17
- Spring Boot 3.2.x
- Spring Security + JWT
- MyBatis-Plus
- MySQL 8.0
- Maven

### 5.2 前端技术栈
- Vue 3.4.x
- Element Plus 2.x
- Vue Router 4.x
- Pinia 2.x
- Axios
- ECharts 5.x
- Vite 5.x

## 6. 角色权限设计

| 角色 | 权限范围 |
|------|----------|
| 学生 | 提交报修、查看进度、评价反馈、查看住宿信息、申请调宿/退宿、借用资产、查看公告 |
| 教职工 | 同学生权限 + 更高的资产借用权限 |
| 维修人员 | 处理报修工单、更新维修进度 |
| 宿舍管理员 | 管理宿舍信息、审批调宿/退宿申请 |
| 资产管理员 | 管理资产信息、审批借用申请、记录维护信息 |
| 系统管理员 | 全部权限，包括用户管理、公告发布、数据统计 |
