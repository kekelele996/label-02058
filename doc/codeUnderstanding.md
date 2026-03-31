# 校园后勤服务系统 - 报修模块代码理解分析报告

## 一、报修工单完整生命周期与状态流转分析

### 1.1 工单状态定义

根据数据库设计（`schema.sql:63`）和实体类定义，工单共有4种状态：

| 状态码 | 状态名称 | 描述 | 对应字段 |
|--------|----------|------|----------|
| 0 | 待处理 | 工单已创建，尚未分配处理人 | `status = 0` |
| 1 | 处理中 | 工单已分配维修人员，正在处理 | `status = 1` |
| 2 | 已完成 | 维修人员标记工单完成 | `status = 2` |
| 3 | 已取消 | 工单被取消，终止流程 | `status = 3` |

### 1.2 完整生命周期状态流转

```
┌─────────────┐     分配工单      ┌─────────────┐     完成工单      ┌─────────────┐
│  待处理(0)  │ ───────────────→  │  处理中(1)  │ ───────────────→  │  已完成(2)  │
└─────────────┘                   └─────────────┘                   └─────────────┘
       │                                │
       │ 取消工单                       │ 取消工单
       ▼                                ▼
┌───────────────────────────────────────────────────────────────────┐
│                        已取消(3)                                   │
└───────────────────────────────────────────────────────────────────┘
```

**状态流转的具体实现位置：**

1. **创建工单 → 待处理(0)**
   - `RepairService.java:66-80` 的 `createOrder()` 方法
   - 代码：`order.setStatus(0)`
   - 自动设置创建时间 `createTime`

2. **待处理 → 处理中(1)**
   - `RepairService.java:82-97` 的 `assignOrder()` 方法
   - 前置校验：必须是状态0才能分配
   - 代码：`order.setStatus(1)`，同时设置 `handlerId` 和 `assignTime`

3. **处理中 → 已完成(2)**
   - `RepairService.java:99-119` 的 `completeOrder()` 方法
   - 前置校验：必须是状态1才能完成
   - 代码：`order.setStatus(2)`，同时设置 `completeTime`

4. **待处理/处理中 → 已取消(3)**
   - `RepairService.java:121-141` 的 `cancelOrder()` 方法
   - 前置校验：状态2和3不允许取消
   - 代码：`order.setStatus(3)`

### 1.3 状态流转保护机制

在 `RepairService` 中，每个状态变更前都有严格的校验：

```java
// 分配前校验 - RepairService.java:88
if (order.getStatus() != 0) {
    throw new BusinessException("工单状态不允许分配");
}

// 完成前校验 - RepairService.java:105-107
if (order.getStatus() != 1) {
    throw new BusinessException("工单状态不允许完成");
}

// 取消前校验 - RepairService.java:134
if (order.getStatus() == 2 || order.getStatus() == 3) {
    throw new BusinessException("工单状态不允许取消");
}
```

---

## 二、不同角色的操作权限分析

系统定义了6种角色（`schema.sql:213-219`），在报修流程中主要涉及3种核心角色。

### 2.1 权限校验层级

系统采用**双重权限校验机制**：

| 校验层级 | 实现位置 | 技术 |
|---------|---------|------|
| 方法级注解 | Controller层 | Spring Security `@PreAuthorize` |
| 业务逻辑校验 | Service层 | 自定义 `SecurityUtils` 工具类 |

### 2.2 各角色操作权限矩阵

| 操作 | 学生(STUDENT) | 维修人员(REPAIR) | 管理员(ADMIN) | 实现位置 |
|------|--------------|-----------------|--------------|---------|
| 创建工单 | ✅ | ✅ | ✅ | `RepairController:46-50` |
| 查询工单列表 | 仅自己的 | 全部 | 全部 | `RepairController:27-39` |
| 查询工单详情 | ✅ | ✅ | ✅ | `RepairController:41-44` |
| 分配工单 | ❌ | ✅ | ✅ | `RepairController:52-57` |
| 完成工单 | ❌ | 仅分配给自己的 | ✅ | `RepairController:59-64` |
| 取消工单 | 仅自己的 | 自己分配的 | ✅ | `RepairController:66-70` |
| 提交评价 | 仅自己的工单 | ❌ | ❌ | `RepairController:72-76` |
| 查看统计 | ❌ | ❌ | ✅ | `RepairController:83-99` |

### 2.3 关键权限校验实现细节

#### 1. 工单列表数据权限过滤
```java
// RepairController.java:35-37
if (!SecurityUtils.hasRole("ADMIN", "REPAIR")) {
    userId = SecurityUtils.getCurrentUserId();
}
```
**设计思想**：采用数据脱敏方式，非管理员/维修人员只能看到自己的工单，实现了**行级数据权限控制**。

#### 2. 完成工单的权限校验
```java
// RepairService.java:109-113
if (!SecurityUtils.isAdmin() && (order.getHandlerId() == null || !order.getHandlerId().equals(currentUserId))) {
    throw new BusinessException("只能完成分配给自己的工单");
}
```
**设计思想**：管理员拥有全部权限，普通维修人员采用最小权限原则，只能操作分配给自己的工单。

#### 3. 取消工单的权限校验
```java
// RepairService.java:127-133
boolean isOwner = order.getUserId().equals(currentUserId);
boolean isAssignedHandler = order.getHandlerId() != null && order.getHandlerId().equals(currentUserId);
if (!isOwner && !SecurityUtils.isAdmin() && !isAssignedHandler) {
    throw new BusinessException("无权取消此工单");
}
```
**设计思想**：三种角色可以取消工单：创建者、被分配的维修人员、管理员，体现了业务场景的合理性。

---

## 三、报修评价功能实现分析

### 3.1 数据库设计

**报修评价表** (`repair_feedback`) - `schema.sql:74-84`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PRIMARY KEY | 主键 |
| order_id | BIGINT | UNIQUE, NOT NULL | 工单ID（唯一约束保证一个工单只能评价一次） |
| user_id | BIGINT | NOT NULL | 评价人ID |
| rating | TINYINT | NOT NULL | 评分 1-5 |
| content | TEXT | - | 评价内容 |
| create_time | DATETIME | DEFAULT CURRENT_TIMESTAMP | 评价时间 |

**关键设计点**：`order_id` 上的 **UNIQUE约束** 从数据库层面保证了"一个工单只能评价一次"的业务规则。

### 3.2 业务逻辑实现

```java
// RepairService.java:143-171
public void submitFeedback(Long orderId, RepairFeedbackDTO dto) {
    // 1. 工单存在性校验
    RepairOrder order = orderMapper.selectById(orderId);
    
    // 2. 工单状态校验：必须是已完成(2)的工单才能评价
    if (order.getStatus() != 2) {
        throw new BusinessException("工单未完成，不能评价");
    }
    
    // 3. 身份校验：只有工单创建者才能评价
    Long currentUserId = SecurityUtils.getCurrentUserId();
    if (!order.getUserId().equals(currentUserId)) {
        throw new BusinessException("只能评价自己的工单");
    }
    
    // 4. 重复评价校验（数据库UNIQUE约束的双重保护）
    RepairFeedback existing = feedbackMapper.selectOne(...);
    if (existing != null) {
        throw new BusinessException("已经评价过了");
    }
    
    // 5. 插入评价记录
    feedbackMapper.insert(feedback);
}
```

### 3.3 为什么只有工单创建者才能评价？

**设计合理性分析：**

1. **业务场景合理性**
   - 报修服务的接受者是报修学生，只有实际体验维修服务的人才有资格评价
   - 维修人员自评会导致利益冲突，失去评价的客观性
   - 管理员评价没有实际业务意义

2. **数据一致性保证**
   - 评价人 `user_id` 与工单创建人 `user_id` 必须一致
   - 确保评价的真实来源，防止恶意刷评

3. **权限最小化原则**
   - 评价权是报修人的专属权利
   - 符合"谁使用，谁评价"的服务评价基本原则

4. **代码层面的防御性设计**
   ```java
   // 双重保证机制
   // 1. 代码层校验：order.getUserId().equals(currentUserId)
   // 2. 数据库层：repair_feedback.user_id 与 repair_order.user_id 关联
   ```

---

## 四、设计模式与架构思想分析

### 4.1 权限校验的设计模式

#### 1. 门面模式 (Facade Pattern)
**`SecurityUtils` 工具类** - `security/SecurityUtils.java:7-41`

```java
public class SecurityUtils {
    public static Long getCurrentUserId() { ... }
    public static boolean isAdmin() { ... }
    public static boolean hasRole(String... roles) { ... }
}
```

**设计意图**：
- 封装 Spring Security 上下文的复杂操作
- 提供统一的静态方法入口，简化业务代码中的权限判断
- 隐藏 `SecurityContextHolder`、`Authentication` 等底层实现细节

#### 2. 装饰器模式 (Decorator Pattern)
**Spring Security `@PreAuthorize` 注解**

在 Controller 方法上添加注解进行方法级权限控制：
```java
@PreAuthorize("hasAnyRole('ADMIN', 'REPAIR')")
public Result<Void> assignOrder(...)
```

**设计意图**：
- 不修改原有业务方法，通过注解增加权限控制功能
- 权限控制与业务逻辑解耦
- 声明式编程，代码可读性高

### 4.2 状态流转的设计模式

#### 状态模式思想的简化实现

虽然没有使用完整的 State 模式，但代码中体现了状态模式的核心思想：

| 状态模式要素 | 本项目实现 |
|------------|-----------|
| 状态定义 | 4种状态码常量 |
| 状态转移规则 | 各方法前的 if 条件校验 |
| 行为与状态绑定 | `assignOrder`/`completeOrder`/`cancelOrder` |

**优点**：
- 轻量级实现，适合简单的状态机
- 每个状态变更独立封装在各自方法中

**可改进点**：
对于更复杂的状态流转，可以抽取出：
- 状态枚举类 `OrderStatus`
- 状态转移校验器 `StateTransitionValidator`

### 4.3 事务处理

**使用 Spring `@Transactional` 注解** - `RepairService.java:66,82,99,121,143`

所有涉及状态变更的方法都标记了 `@Transactional`，确保：
- 工单状态更新的原子性
- 异常时的自动回滚
- 数据一致性

---

## 五、分层架构分析（Controller-Service-Mapper）

### 5.1 各层职责划分

#### 1. Controller 层 - `RepairController.java`

**核心职责**：HTTP请求入口、参数校验、权限初检、响应封装

| 职责 | 实现方式 |
|------|---------|
| 路由映射 | `@GetMapping`/`@PostMapping`/`@PutMapping` |
| 参数校验 | `@Valid` + Jakarta Validation |
| 权限控制 | `@PreAuthorize` + `SecurityUtils` |
| 响应统一 | `Result<T>` 封装 |
| 数据过滤 | 根据角色自动过滤查询条件 |

**技术细节**：
```java
// DTO 模式：使用 RepairOrderDTO 接收请求，隔离内部实体
public Result<Void> createOrder(@Valid @RequestBody RepairOrderDTO dto)
```

#### 2. Service 层 - `RepairService.java`

**核心职责**：业务逻辑、状态校验、事务控制、日志记录、数据转换

| 职责 | 实现方式 |
|------|---------|
| 业务校验 | 状态流转前置检查、权限二次校验 |
| 事务管理 | `@Transactional` 声明式事务 |
| 数据转换 | DTO → Entity 对象转换 |
| 业务日志 | `@Slf4j` 记录关键操作日志 |
| 数据聚合 | 工单 + 评价信息关联查询 |

**Spring Boot 3.2 特性使用**：
- 构造器注入：`@RequiredArgsConstructor` 替代 `@Autowired`
- 支持 `java.time.LocalDateTime` 新时间API

#### 3. Mapper 层 - `RepairOrderMapper.java`

**核心职责**：数据访问、复杂查询、统计分析

| 职责 | 实现技术 |
|------|---------|
| 基础CRUD | MyBatis-Plus `BaseMapper` 继承 |
| 分页查询 | MyBatis-Plus `IPage` + 动态SQL |
| 关联查询 | `LEFT JOIN` 多表联查 |
| 统计分析 | 原生 SQL 聚合查询 |

**MyBatis-Plus 特性使用**：
```java
// 1. 继承 BaseMapper 获得 17+ 基础 CRUD 方法
public interface RepairOrderMapper extends BaseMapper<RepairOrder>

// 2. 内置分页插件支持，无需手动编写 count SQL
IPage<RepairOrder> selectOrderPage(IPage<RepairOrder> page, ...)

// 3. LambdaQueryWrapper 类型安全查询
new LambdaQueryWrapper<RepairFeedback>().eq(RepairFeedback::getOrderId, orderId)
```

### 5.2 数据流向图

```
客户端请求
    ↓
[Controller]
    ├─ 参数校验（@Valid）
    ├─ 权限校验（@PreAuthorize / SecurityUtils）
    └─ DTO 参数接收
        ↓
[Service]
    ├─ 业务规则校验
    ├─ 状态流转校验
    ├─ 权限二次校验
    ├─ 事务控制（@Transactional）
    ├─ DTO → Entity 转换
    └─ 业务逻辑处理
        ↓
[Mapper]
    ├─ MyBatis-Plus BaseMapper CRUD
    ├─ 自定义多表关联查询
    ├─ 动态SQL条件拼接
    └─ 数据库 SQL 执行
        ↓
MySQL 数据库
```

### 5.3 Spring Security 集成细节

1. **认证机制**：JWT Token 认证
   - `JwtAuthenticationFilter`：从请求头提取 Token 并验证
   - `UserPrincipal`：封装用户身份和权限信息

2. **授权机制**：
   - 基于角色的访问控制（RBAC）
   - `role_code` 作为权限标识（ADMIN/STUDENT/REPAIR等）

3. **Security 配置**：
   - 白名单路径：`/api/auth/**` 公开访问
   - 其他路径需要认证
   - 支持 CORS 跨域配置

---

## 六、技术栈实现总结

| 技术 | 版本 | 应用场景 |
|------|------|---------|
| Spring Boot | 3.2 | 基础框架、依赖注入、自动配置、声明式事务 |
| MyBatis-Plus | - | 简化 CRUD、分页插件、Lambda 查询、代码生成 |
| Spring Security | 6.x | JWT 认证、方法级 `@PreAuthorize` 权限控制 |
| Lombok | - | `@Data`/`@RequiredArgsConstructor`/`@Slf4j` 减少样板代码 |
| MySQL 8.x | - | 业务数据持久化、外键约束、UNIQUE 约束 |

---

## 七、代码优点与可优化建议

### ✅ 优点总结

1. **分层清晰**：经典的三层架构，职责单一，符合开闭原则
2. **防御式编程**：双重校验（Controller + Service），数据库约束兜底
3. **权限设计严谨**：RBAC + 数据行级权限 + 业务规则校验
4. **状态机完整**：状态流转清晰，前置校验完善
5. **事务保障**：所有写操作都有事务保护
6. **命名规范**：方法名见名知意，符合 RESTful 规范

### 💡 可优化方向

1. **状态枚举化**：将状态码抽为枚举 `OrderStatusEnum`，避免魔法值
2. **异常分层**：自定义更细分的业务异常（如 `StatusTransitionException`）
3. **策略模式**：对于复杂的权限校验可使用策略模式
4. **事件驱动**：状态变更可发布 Spring Event，便于扩展通知功能
5. **乐观锁**：工单状态变更添加 `version` 字段防止并发更新冲突
