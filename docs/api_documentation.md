# 校园后勤服务系统 - API接口文档

## 基础信息

- 基础路径：`/api`
- 认证方式：Bearer Token (JWT)
- 请求头：`Authorization: Bearer {token}`

## 通用响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

## 1. 认证模块

### 1.1 用户登录
- **POST** `/api/auth/login`
- **请求体**：
```json
{
  "username": "admin",
  "password": "admin123"
}
```
- **响应**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "userId": 1,
    "username": "admin",
    "realName": "系统管理员",
    "roleCode": "ADMIN",
    "roleName": "系统管理员"
  }
}
```

### 1.2 获取当前用户信息
- **GET** `/api/auth/info`
- **响应**：用户详细信息

### 1.3 修改密码
- **PUT** `/api/auth/password`
- **请求体**：
```json
{
  "oldPassword": "123456",
  "newPassword": "654321"
}
```

### 1.4 退出登录
- **POST** `/api/auth/logout`

## 2. 用户管理模块

### 2.1 分页查询用户
- **GET** `/api/users`
- **权限**：ADMIN
- **参数**：
  - `page`: 页码，默认1
  - `size`: 每页数量，默认10
  - `keyword`: 搜索关键词（用户名/姓名/学号）
  - `roleId`: 角色ID
  - `status`: 状态（0-禁用，1-启用）
- **响应**：
```json
{
  "code": 200,
  "data": {
    "records": [...],
    "total": 100,
    "current": 1,
    "size": 10
  }
}
```

### 2.2 获取用户详情
- **GET** `/api/users/{id}`
- **权限**：ADMIN

### 2.3 创建用户
- **POST** `/api/users`
- **权限**：ADMIN
- **请求体**：
```json
{
  "username": "newuser",
  "password": "123456",
  "realName": "新用户",
  "phone": "13800000000",
  "email": "user@example.com",
  "studentNo": "2024001",
  "roleId": 2,
  "status": 1
}
```

### 2.4 更新用户
- **PUT** `/api/users/{id}`
- **权限**：ADMIN

### 2.5 删除用户
- **DELETE** `/api/users/{id}`
- **权限**：ADMIN

### 2.6 更新用户状态
- **PUT** `/api/users/{id}/status?status=0`
- **权限**：ADMIN

### 2.7 重置密码
- **PUT** `/api/users/{id}/reset-password`
- **权限**：ADMIN

### 2.8 获取角色列表
- **GET** `/api/users/roles`

## 3. 报修服务模块

### 3.1 分页查询报修工单
- **GET** `/api/repairs`
- **参数**：
  - `page`, `size`: 分页参数
  - `userId`: 用户ID（非管理员自动过滤）
  - `status`: 状态（0-待处理，1-处理中，2-已完成，3-已取消）
  - `typeId`: 报修类型ID
  - `keyword`: 搜索关键词

### 3.2 获取报修详情
- **GET** `/api/repairs/{id}`

### 3.3 提交报修
- **POST** `/api/repairs`
- **请求体**：
```json
{
  "repairTypeId": 1,
  "title": "水管漏水",
  "description": "卫生间水管漏水严重",
  "location": "1号楼101室"
}
```

### 3.4 分配处理人
- **PUT** `/api/repairs/{id}/assign?handlerId=4`
- **权限**：ADMIN, REPAIR

### 3.5 完成报修
- **PUT** `/api/repairs/{id}/complete`
- **权限**：ADMIN, REPAIR

### 3.6 取消报修
- **PUT** `/api/repairs/{id}/cancel`

### 3.7 提交评价
- **POST** `/api/repairs/{id}/feedback`
- **请求体**：
```json
{
  "rating": 5,
  "content": "服务很好，维修及时"
}
```

### 3.8 获取报修类型
- **GET** `/api/repairs/types`

## 4. 宿舍管理模块

### 4.1 获取宿舍楼列表
- **GET** `/api/dorms/buildings`

### 4.2 分页查询房间
- **GET** `/api/dorms/rooms`
- **参数**：`buildingId`, `floor`, `status`, `keyword`

### 4.3 获取可用房间
- **GET** `/api/dorms/rooms/available`

### 4.4 创建房间
- **POST** `/api/dorms/rooms`
- **权限**：ADMIN, DORM_ADMIN
- **请求体**：
```json
{
  "buildingId": 1,
  "roomNo": "301",
  "floor": 3,
  "capacity": 4,
  "status": 1
}
```

### 4.5 分页查询申请
- **GET** `/api/dorms/applications`
- **参数**：`type`（1-调宿，2-退宿），`status`

### 4.6 提交申请
- **POST** `/api/dorms/applications`
- **请求体**：
```json
{
  "type": 1,
  "toRoomId": 5,
  "reason": "与室友作息时间不一致"
}
```

### 4.7 审批申请
- **PUT** `/api/dorms/applications/{id}/approve?approved=true&remark=同意`
- **权限**：ADMIN, DORM_ADMIN

### 4.8 获取我的住宿信息
- **GET** `/api/dorms/my-info`

## 5. 资产管理模块

### 5.1 分页查询资产
- **GET** `/api/assets`
- **参数**：`categoryId`, `status`（0-报废，1-闲置，2-在用，3-借出，4-维修中），`keyword`

### 5.2 创建资产
- **POST** `/api/assets`
- **权限**：ADMIN, ASSET_ADMIN
- **请求体**：
```json
{
  "assetCode": "E003",
  "assetName": "打印机",
  "categoryId": 1,
  "specification": "HP LaserJet",
  "location": "办公室",
  "purchasePrice": 2000.00,
  "purchaseDate": "2024-01-01",
  "status": 1
}
```

### 5.3 分页查询借用记录
- **GET** `/api/assets/borrows`
- **参数**：`userId`, `assetId`, `status`（0-借用中，1-已归还，2-逾期）

### 5.4 申请借用
- **POST** `/api/assets/borrows`
- **请求体**：
```json
{
  "assetId": 1,
  "expectedReturnTime": "2024-12-31T18:00:00",
  "remark": "教学使用"
}
```

### 5.5 归还资产
- **PUT** `/api/assets/borrows/{id}/return`

### 5.6 获取资产分类
- **GET** `/api/assets/categories`

## 6. 公告通知模块

### 6.1 分页查询公告
- **GET** `/api/announcements`
- **参数**：`type`（1-通知，2-公告，3-新闻），`status`（0-草稿，1-已发布，2-已下架），`keyword`

### 6.2 创建公告
- **POST** `/api/announcements`
- **权限**：ADMIN
- **请求体**：
```json
{
  "title": "关于暑期安排的通知",
  "content": "通知内容...",
  "type": 1,
  "isTop": 0
}
```

### 6.3 发布/下架公告
- **PUT** `/api/announcements/{id}/publish?publish=true`
- **权限**：ADMIN

### 6.4 置顶/取消置顶
- **PUT** `/api/announcements/{id}/top`
- **权限**：ADMIN

## 7. 统计分析模块

### 7.1 获取仪表盘数据
- **GET** `/api/statistics/dashboard`
- **权限**：ADMIN
- **响应**：
```json
{
  "code": 200,
  "data": {
    "userCount": 100,
    "repairTotal": 500,
    "repairPending": 20,
    "repairProcessing": 15,
    "repairCompleted": 450,
    "dormTotal": 1000,
    "dormOccupied": 850,
    "assetTotal": 200,
    "assetAvailable": 50,
    "announcementCount": 10,
    "avgRating": 4.5
  }
}
```

### 7.2 获取报修趋势
- **GET** `/api/statistics/repair-trend`
- **权限**：ADMIN

### 7.3 获取满意度统计
- **GET** `/api/statistics/satisfaction`
- **权限**：ADMIN

### 7.4 获取资产使用统计
- **GET** `/api/statistics/asset-usage`
- **权限**：ADMIN

### 7.5 获取宿舍入住率
- **GET** `/api/statistics/dorm-occupancy`
- **权限**：ADMIN

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 参数错误 |
| 401 | 未登录或登录过期 |
| 403 | 无权限访问 |
| 500 | 服务器内部错误 |
