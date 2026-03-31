# 校园后勤服务系统 - 数据库设计文档

## 1. 数据库概述

- 数据库类型：MySQL 8.0
- 字符集：utf8mb4
- 排序规则：utf8mb4_unicode_ci
- 存储引擎：InnoDB

## 2. 数据库ER图

```mermaid
erDiagram
    sys_user ||--o{ repair_order : creates
    sys_user ||--o{ dorm_application : submits
    sys_user ||--o{ asset_borrow : borrows
    sys_user }|--|| sys_role : has
    sys_user }o--o| dorm_room : lives_in
    
    repair_order ||--o| repair_feedback : has
    repair_order }|--|| repair_type : belongs_to
    
    dorm_building ||--|{ dorm_room : contains
    dorm_room ||--o{ dorm_application : involves
    
    asset ||--o{ asset_borrow : borrowed
    asset ||--o{ asset_maintenance : maintained
    asset }|--|| asset_category : belongs_to
    
    announcement ||--|| sys_user : published_by
```

## 3. 数据表详细设计

### 3.1 sys_role（角色表）

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | INT | PRIMARY KEY, AUTO_INCREMENT | - | 角色ID |
| role_name | VARCHAR(50) | NOT NULL | - | 角色名称 |
| role_code | VARCHAR(50) | NOT NULL, UNIQUE | - | 角色编码 |
| description | VARCHAR(200) | - | NULL | 描述 |
| create_time | DATETIME | - | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**预置数据：**
| id | role_name | role_code |
|----|-----------|-----------|
| 1 | 系统管理员 | ADMIN |
| 2 | 学生 | STUDENT |
| 3 | 教职工 | TEACHER |
| 4 | 维修人员 | REPAIR |
| 5 | 宿舍管理员 | DORM_ADMIN |
| 6 | 资产管理员 | ASSET_ADMIN |

### 3.2 sys_user（用户表）

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | - | 用户ID |
| username | VARCHAR(50) | NOT NULL, UNIQUE | - | 用户名 |
| password | VARCHAR(200) | NOT NULL | - | 密码(BCrypt加密) |
| real_name | VARCHAR(50) | - | NULL | 真实姓名 |
| phone | VARCHAR(20) | - | NULL | 手机号 |
| email | VARCHAR(100) | - | NULL | 邮箱 |
| student_no | VARCHAR(50) | - | NULL | 学号/工号 |
| role_id | INT | NOT NULL, FK | - | 角色ID |
| dorm_room_id | BIGINT | FK | NULL | 宿舍房间ID |
| avatar | VARCHAR(500) | - | NULL | 头像URL |
| status | TINYINT | - | 1 | 状态：0-禁用，1-启用 |
| deleted | TINYINT | - | 0 | 删除标记：0-未删除，1-已删除 |
| create_time | DATETIME | - | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引：**
- `idx_username` (username)
- `idx_role_id` (role_id)
- `idx_student_no` (student_no)

### 3.3 repair_type（报修类型表）

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | INT | PRIMARY KEY, AUTO_INCREMENT | - | 类型ID |
| type_name | VARCHAR(50) | NOT NULL | - | 类型名称 |
| description | VARCHAR(200) | - | NULL | 描述 |
| sort_order | INT | - | 0 | 排序 |
| status | TINYINT | - | 1 | 状态 |
| create_time | DATETIME | - | CURRENT_TIMESTAMP | 创建时间 |

**预置数据：**
- 水电维修、门窗维修、家具维修、网络故障、空调维修、其他

### 3.4 repair_order（报修工单表）

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | - | 工单ID |
| order_no | VARCHAR(50) | NOT NULL, UNIQUE | - | 工单编号 |
| user_id | BIGINT | NOT NULL, FK | - | 报修人ID |
| repair_type_id | INT | NOT NULL, FK | - | 报修类型ID |
| title | VARCHAR(100) | NOT NULL | - | 报修标题 |
| description | TEXT | - | NULL | 问题描述 |
| location | VARCHAR(200) | - | NULL | 报修地点 |
| images | VARCHAR(1000) | - | NULL | 图片URL(逗号分隔) |
| status | TINYINT | - | 0 | 状态：0-待处理，1-处理中，2-已完成，3-已取消 |
| handler_id | BIGINT | FK | NULL | 处理人ID |
| create_time | DATETIME | - | CURRENT_TIMESTAMP | 创建时间 |
| assign_time | DATETIME | - | NULL | 分配时间 |
| complete_time | DATETIME | - | NULL | 完成时间 |
| update_time | DATETIME | - | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引：**
- `idx_order_no` (order_no)
- `idx_user_id` (user_id)
- `idx_status` (status)
- `idx_create_time` (create_time)

### 3.5 repair_feedback（报修评价表）

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | - | 评价ID |
| order_id | BIGINT | NOT NULL, UNIQUE, FK | - | 工单ID |
| user_id | BIGINT | NOT NULL, FK | - | 评价人ID |
| rating | TINYINT | NOT NULL | - | 评分：1-5 |
| content | TEXT | - | NULL | 评价内容 |
| create_time | DATETIME | - | CURRENT_TIMESTAMP | 创建时间 |

### 3.6 dorm_building（宿舍楼表）

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | INT | PRIMARY KEY, AUTO_INCREMENT | - | 楼栋ID |
| building_name | VARCHAR(50) | NOT NULL | - | 楼栋名称 |
| building_code | VARCHAR(20) | NOT NULL, UNIQUE | - | 楼栋编码 |
| floor_count | INT | - | 1 | 楼层数 |
| description | VARCHAR(200) | - | NULL | 描述 |
| status | TINYINT | - | 1 | 状态 |
| create_time | DATETIME | - | CURRENT_TIMESTAMP | 创建时间 |

### 3.7 dorm_room（宿舍房间表）

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | - | 房间ID |
| building_id | INT | NOT NULL, FK | - | 楼栋ID |
| room_no | VARCHAR(20) | NOT NULL | - | 房间号 |
| floor | INT | NOT NULL | - | 楼层 |
| capacity | INT | - | 4 | 容纳人数 |
| current_count | INT | - | 0 | 当前人数 |
| status | TINYINT | - | 1 | 状态：0-不可用，1-可用 |
| create_time | DATETIME | - | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**唯一约束：** `uk_building_room` (building_id, room_no)

### 3.8 dorm_application（宿舍申请表）

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | - | 申请ID |
| application_no | VARCHAR(50) | NOT NULL, UNIQUE | - | 申请编号 |
| user_id | BIGINT | NOT NULL, FK | - | 申请人ID |
| type | TINYINT | NOT NULL | - | 类型：1-调宿，2-退宿 |
| from_room_id | BIGINT | FK | NULL | 原房间ID |
| to_room_id | BIGINT | FK | NULL | 目标房间ID |
| reason | TEXT | - | NULL | 申请原因 |
| status | TINYINT | - | 0 | 状态：0-待审批，1-已通过，2-已拒绝 |
| handler_id | BIGINT | FK | NULL | 处理人ID |
| handle_remark | VARCHAR(500) | - | NULL | 处理备注 |
| create_time | DATETIME | - | CURRENT_TIMESTAMP | 创建时间 |
| handle_time | DATETIME | - | NULL | 处理时间 |

### 3.9 asset_category（资产分类表）

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | INT | PRIMARY KEY, AUTO_INCREMENT | - | 分类ID |
| category_name | VARCHAR(50) | NOT NULL | - | 分类名称 |
| description | VARCHAR(200) | - | NULL | 描述 |
| sort_order | INT | - | 0 | 排序 |
| status | TINYINT | - | 1 | 状态 |
| create_time | DATETIME | - | CURRENT_TIMESTAMP | 创建时间 |

**预置数据：**
- 电子设备、办公家具、教学设备、体育器材、其他

### 3.10 asset（资产表）

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | - | 资产ID |
| asset_code | VARCHAR(50) | NOT NULL, UNIQUE | - | 资产编码 |
| asset_name | VARCHAR(100) | NOT NULL | - | 资产名称 |
| category_id | INT | NOT NULL, FK | - | 分类ID |
| specification | VARCHAR(200) | - | NULL | 规格型号 |
| location | VARCHAR(200) | - | NULL | 存放位置 |
| status | TINYINT | - | 1 | 状态：0-报废，1-闲置，2-在用，3-借出，4-维修中 |
| purchase_price | DECIMAL(10,2) | - | NULL | 购买价格 |
| purchase_date | DATE | - | NULL | 购买日期 |
| deleted | TINYINT | - | 0 | 删除标记 |
| create_time | DATETIME | - | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引：**
- `idx_asset_code` (asset_code)
- `idx_category_id` (category_id)
- `idx_status` (status)

### 3.11 asset_borrow（资产借用表）

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | - | 借用ID |
| borrow_no | VARCHAR(50) | NOT NULL, UNIQUE | - | 借用编号 |
| asset_id | BIGINT | NOT NULL, FK | - | 资产ID |
| user_id | BIGINT | NOT NULL, FK | - | 借用人ID |
| borrow_time | DATETIME | NOT NULL | - | 借用时间 |
| expected_return_time | DATETIME | NOT NULL | - | 预计归还时间 |
| actual_return_time | DATETIME | - | NULL | 实际归还时间 |
| status | TINYINT | - | 0 | 状态：0-借用中，1-已归还，2-逾期 |
| remark | TEXT | - | NULL | 备注 |
| create_time | DATETIME | - | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

### 3.12 asset_maintenance（资产维护表）

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | - | 维护ID |
| asset_id | BIGINT | NOT NULL, FK | - | 资产ID |
| handler_id | BIGINT | NOT NULL, FK | - | 维护人ID |
| description | TEXT | - | NULL | 维护描述 |
| cost | DECIMAL(10,2) | - | NULL | 维护费用 |
| maintenance_time | DATETIME | NOT NULL | - | 维护时间 |
| complete_time | DATETIME | - | NULL | 完成时间 |
| status | TINYINT | - | 0 | 状态：0-维护中，1-已完成 |
| create_time | DATETIME | - | CURRENT_TIMESTAMP | 创建时间 |

### 3.13 announcement（公告表）

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | - | 公告ID |
| title | VARCHAR(200) | NOT NULL | - | 标题 |
| content | TEXT | NOT NULL | - | 内容 |
| type | TINYINT | - | 1 | 类型：1-通知，2-公告，3-新闻 |
| publisher_id | BIGINT | NOT NULL, FK | - | 发布人ID |
| status | TINYINT | - | 0 | 状态：0-草稿，1-已发布，2-已下架 |
| is_top | TINYINT | - | 0 | 是否置顶 |
| publish_time | DATETIME | - | NULL | 发布时间 |
| create_time | DATETIME | - | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引：**
- `idx_status` (status)
- `idx_publish_time` (publish_time)

## 4. 数据库关系说明

### 4.1 外键关系
- `sys_user.role_id` → `sys_role.id`
- `sys_user.dorm_room_id` → `dorm_room.id`
- `repair_order.user_id` → `sys_user.id`
- `repair_order.repair_type_id` → `repair_type.id`
- `repair_order.handler_id` → `sys_user.id`
- `repair_feedback.order_id` → `repair_order.id`
- `dorm_room.building_id` → `dorm_building.id`
- `dorm_application.user_id` → `sys_user.id`
- `asset.category_id` → `asset_category.id`
- `asset_borrow.asset_id` → `asset.id`
- `asset_borrow.user_id` → `sys_user.id`
- `asset_maintenance.asset_id` → `asset.id`
- `announcement.publisher_id` → `sys_user.id`

### 4.2 逻辑删除
以下表使用逻辑删除（deleted字段）：
- sys_user
- asset

## 5. 数据库优化建议

1. **索引优化**：已为常用查询字段建立索引
2. **分页查询**：使用MyBatis-Plus分页插件，限制单次查询最大500条
3. **连接池**：使用HikariCP连接池，配置合理的连接数
4. **字符集**：统一使用utf8mb4支持emoji等特殊字符
