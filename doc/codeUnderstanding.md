# 校园后勤服务系统 - 报修模块代码理解分析报告

## 一、报修工单完整生命周期分析

### 1.1 工单状态定义

根据 `RepairOrder.java:19` 和 `schema.sql:63`，工单状态采用整数编码：

| 状态编码 | 状态名称 | 说明 |
|---------|---------|------|
| 0 | 待处理 | 工单已创建，尚未分配处理人 |
| 1 | 处理中 | 工单已分配给维修人员，正在处理 |
| 2 | 已完成 | 维修人员已标记工单完成 |
| 3 | 已取消 | 工单被创建者、管理员或维修人员取消 |

### 1.2 完整状态流转路径

```
创建 → 待处理(0) ──分配处理人──→ 处理中(1) ──完成维修──→ 已完成(2) ──评价──→ 流程结束
                  │
                  └────────────取消──────────→ 已取消(3)
```

**详细状态流转过程：**

1.  **创建工单** (`RepairService.java:66-80`)
    - 学生提交报修申请
    - 系统自动生成工单编号（雪花算法）
    - 状态初始化为 `0（待处理）`
    - 记录创建人、报修类型、位置、描述、图片等信息

2.  **分配工单** (`RepairService.java:82-97`)
    - 前置条件：工单状态必须为 `0（待处理）`
    - 管理员或维修人员指定处理人
    - 状态变更为 `1（处理中）`
    - 记录分配时间和处理人ID

3.  **完成工单** (`RepairService.java:99-119`)
    - 前置条件：工单状态必须为 `1（处理中）`
    - 维修人员只能完成分配给自己的工单
    - 状态变更为 `2（已完成）`
    - 记录完成时间

4.  **取消工单** (`RepairService.java:121-141`)
    - 前置条件：工单状态不能是 `2（已完成）` 或 `3（已取消）`
    - 状态变更为 `3（已取消）`
    - 创建者、管理员、分配的处理人均可取消

---

## 二、不同角色操作权限分析

### 2.1 权限校验机制

系统采用 **双重权限校验** 机制：
1.  **Controller层注解校验**：Spring Security `@PreAuthorize` 注解
2.  **Service层业务校验**：`SecurityUtils` 工具类 + 业务逻辑校验

### 2.2 各角色权限矩阵

| 操作 | 学生(STUDENT) | 维修人员(REPAIR) | 管理员(ADMIN) | 校验位置 |
|-----|-------------|----------------|-------------|---------|
| 创建工单 | ✅ | ✅ | ✅ | - |
| 查看工单列表 | 仅查看自己 | 查看全部 | 查看全部 | `RepairController.java:35-37` |
| 查看工单详情 | ✅ | ✅ | ✅ | - |
| 分配处理人 | ❌ | ✅ | ✅ | `RepairController.java:53` @PreAuthorize |
| 标记完成 | ❌ | 仅自己分配的 | ✅ | `RepairService.java:110-113` |
| 取消工单 | 仅自己创建的 | 仅自己分配的 | ✅ | `RepairService.java:127-133` |
| 提交评价 | 仅自己创建的 | ❌ | ❌ | `RepairService.java:152-155` |
| 查看统计趋势 | ❌ | ❌ | ✅ | `RepairController.java:84,90,96` @PreAuthorize |

### 2.3 权限实现细节

**数据权限过滤** (`RepairController.java:35-37`)：
```java
// 非管理员和维修人员只能查看自己的工单
if (!SecurityUtils.hasRole("ADMIN", "REPAIR")) {
    userId = SecurityUtils.getCurrentUserId();
}
```

**业务权限校验** (`RepairService.java:127-133`)：
```java
boolean isOwner = order.getUserId().equals(currentUserId);
boolean isAssignedHandler = order.getHandlerId() != null && order.getHandlerId().equals(currentUserId);
if (!isOwner && !SecurityUtils.isAdmin() && !isAssignedHandler) {
    throw new BusinessException("无权取消此工单");
}
```

---

## 三、报修评价功能实现分析

### 3.1 数据库设计

**repair_feedback 表** (`schema.sql:74-84`)：
- `order_id`：工单ID，唯一约束，确保一个工单只能评价一次
- `user_id`：评价人ID
- `rating`：评分（1-5分）
- `content`：评价内容
- `create_time`：评价时间

### 3.2 评价实现逻辑

**评价提交流程** (`RepairService.java:143-171`)：

1.  **状态校验**：工单状态必须为 `2（已完成）`
2.  **身份校验**：只能是工单创建者才能评价
3.  **重复评价校验**：检查该工单是否已有评价记录
4.  **保存评价**：插入评价记录到 repair_feedback 表

### 3.3 为什么只有工单创建者才能评价

**设计原因分析：**

1.  **业务合理性**：
    - 报修服务的直接体验者是报修人
    - 只有报修人能够准确评估维修质量和服务态度
    - 避免无关人员恶意评价或刷分

2.  **技术实现依据** (`RepairService.java:152-155`)：
    ```java
    if (!order.getUserId().equals(currentUserId)) {
        throw new BusinessException("只能评价自己的工单");
    }
    ```

3.  **数据一致性保证**：
    - 评价表的 `user_id` 与工单表的 `user_id` 保持一致
    - 通过数据库外键约束保证引用完整性

---

## 四、设计模式与架构思想分析

### 4.1 权限校验设计模式

**1. 门面模式 (Facade Pattern)**
- `SecurityUtils.java` 作为安全门面，封装 Spring Security 上下文操作
- 提供统一的权限检查接口，隐藏底层实现细节
- 示例：`hasRole()`, `isAdmin()`, `getCurrentUserId()`

**2. AOP 注解驱动权限**
- Spring Security `@PreAuthorize` 注解实现声明式权限控制
- 在 Controller 层进行第一道权限拦截
- 与 Service 层业务权限形成双重防护

### 4.2 状态流转处理设计

**状态机思想 (State Pattern)**
- 每个状态变更都有严格的前置条件检查
- 非法状态转换直接抛出业务异常
- 示例 (`RepairService.java:88-89`)：
  ```java
  if (order.getStatus() != 0) {
      throw new BusinessException("工单状态不允许分配");
  }
  ```

**关键特性：**
- 状态不可逆：已完成/已取消的工单不能回到待处理状态
- 操作原子性：使用 `@Transactional` 保证状态变更的事务性
- 操作日志：每个状态变更都记录日志

### 4.3 分层架构分析

#### Controller 层 (`RepairController.java`)
**职责：**
- 接收 HTTP 请求，参数校验
- 权限前置校验（@PreAuthorize）
- 统一结果封装（Result）
- 调用 Service 层业务逻辑

**数据流向：**
```
HTTP 请求 → DTO 校验 → 权限过滤 → Service 调用 → Result 响应
```

#### Service 层 (`RepairService.java`)
**职责：**
- 业务逻辑处理
- 业务规则校验（状态、权限、重复操作）
- 事务管理（@Transactional）
- 数据聚合处理
- 日志记录

**核心设计：**
- 使用 `@Transactional` 确保操作原子性
- 抛出 `BusinessException` 进行业务异常传递
- 聚合多个 Mapper 操作

#### Mapper 层
**职责：**
- 数据库 CRUD 操作
- 复杂查询分页处理
- 数据关联查询

**技术实现：**
- 基于 MyBatis-Plus 封装
- 自定义分页查询 `selectOrderPage`
- 统计分析查询

---

## 五、技术实现细节

### 5.1 Spring Boot 3.2 特性应用

1.  **构造器注入**：使用 `@RequiredArgsConstructor` 替代 `@Autowired`
2.  **函数式编程**：Lambda 表达式配置 Spring Security
3.  **Java 17+ 特性**：使用 LocalDateTime 等新时间 API

### 5.2 MyBatis-Plus 应用

1.  **条件构造器**：`LambdaQueryWrapper` 类型安全查询
2.  **分页插件**：`IPage` 分页对象自动处理
3.  **主键策略**：雪花算法生成工单编号
4.  **逻辑字段处理**：`@TableField(exist = false)` 标记非持久化字段

### 5.3 Spring Security 应用

1.  **无状态认证**：JWT Token 认证，SessionCreationPolicy.STATELESS
2.  **方法级安全**：`@EnableMethodSecurity` 启用注解权限
3.  **全局异常处理**：统一处理认证和授权异常
4.  **上下文工具**：`SecurityContextHolder` 获取当前用户信息

---

## 六、代码优化建议

### 6.1 状态枚举优化
**当前问题**：使用魔法数字表示状态

**优化方案**：定义枚举类
```java
public enum RepairOrderStatus {
    PENDING(0, "待处理"),
    PROCESSING(1, "处理中"),
    COMPLETED(2, "已完成"),
    CANCELLED(3, "已取消");
    
    private final int code;
    private final String desc;
}
```

### 6.2 状态模式重构
**当前问题**：状态校验逻辑分散在各个方法中

**优化方案**：引入状态模式，每个状态类处理自身的转换逻辑

### 6.3 权限注解统一
**当前问题**：权限校验分散在 Controller 和 Service 层

**优化方案**：使用自定义注解 + AOP 统一处理权限校验
