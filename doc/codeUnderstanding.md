# 校园后勤服务系统报修模块代码理解分析

## 1. 报修工单完整生命周期

### 1.1 状态定义

根据 `schema.sql:63` 和 `RepairOrder.java:19`，报修工单有四种状态：

- **0 - 待处理**：工单刚创建，等待分配维修人员
- **1 - 处理中**：工单已分配给维修人员，正在处理
- **2 - 已完成**：维修工作已完成
- **3 - 已取消**：工单已被取消

### 1.2 完整状态流转图

```
创建 → [状态: 0 待处理] 
         ↓ (分配操作: assignOrder)
         [状态: 1 处理中]
         ↓ (完成操作: completeOrder)
         [状态: 2 已完成]
         ↓ (评价操作: submitFeedback)
         流程结束
         
[状态: 0 待处理] → (取消操作: cancelOrder) → [状态: 3 已取消]
[状态: 1 处理中] → (取消操作: cancelOrder) → [状态: 3 已取消]
```

### 1.3 状态流转详细说明

| 当前状态 | 可转换的目标状态 | 触发操作 | 限制条件 |
|---------|----------------|---------|---------|
| 0-待处理 | 1-处理中 | assignOrder | 必须是ADMIN或REPAIR角色 |
| 0-待处理 | 3-已取消 | cancelOrder | 创建者、ADMIN或分配的维修人员 |
| 1-处理中 | 2-已完成 | completeOrder | 只能是分配给自己的工单(REPAIR)或ADMIN |
| 1-处理中 | 3-已取消 | cancelOrder | 创建者、ADMIN或分配的维修人员 |
| 2-已完成 | - | - | 状态不可变更 |
| 3-已取消 | - | - | 状态不可变更 |

---

## 2. 不同角色的操作权限

### 2.1 角色定义 (schema.sql:213-219)

系统定义了6个角色，其中与报修流程相关的角色有：

- **ADMIN（系统管理员）**：最高权限
- **STUDENT（学生）**：报修工单创建者
- **REPAIR（维修人员）**：处理报修工单
- **其他角色**：TEACHER、DORM_ADMIN、ASSET_ADMIN

### 2.2 各角色权限详情

#### 学生 (STUDENT)
| 功能 | 接口位置 | 权限说明 |
|-----|---------|---------|
| 创建工单 | RepairController:46-50 | ✅ 允许创建 |
| 查询工单 | RepairController:26-39 | ✅ 只能查看自己的工单 |
| 取消工单 | RepairController:66-70 | ✅ 可以取消自己的待处理或处理中工单 |
| 评价工单 | RepairController:72-76 | ✅ 可以评价自己已完成的工单 |
| 分配工单 | RepairController:52-57 | ❌ 无权 |
| 完成工单 | RepairController:59-64 | ❌ 无权 |

#### 维修人员 (REPAIR)
| 功能 | 接口位置 | 权限说明 |
|-----|---------|---------|
| 创建工单 | RepairController:46-50 | ✅ 允许创建 |
| 查询工单 | RepairController:26-39 | ✅ 可以查看所有工单 |
| 取消工单 | RepairController:66-70 | ✅ 可以取消分配给自己的处理中工单 |
| 分配工单 | RepairController:52-57 | ✅ 可以分配工单 |
| 完成工单 | RepairController:59-64 | ✅ 只能完成分配给自己的处理中工单 |
| 评价工单 | RepairController:72-76 | ❌ 无权评价他人工单 |

#### 管理员 (ADMIN)
| 功能 | 接口位置 | 权限说明 |
|-----|---------|---------|
| 创建工单 | RepairController:46-50 | ✅ 允许创建 |
| 查询工单 | RepairController:26-39 | ✅ 可以查看所有工单 |
| 取消工单 | RepairController:66-70 | ✅ 可以取消任何待处理或处理中工单 |
| 分配工单 | RepairController:52-57 | ✅ 可以分配工单 |
| 完成工单 | RepairController:59-64 | ✅ 可以完成任何处理中工单 |
| 评价工单 | RepairController:72-76 | ❌ 无权评价他人工单 |
| 统计报表 | RepairController:83-99 | ✅ 可以查看统计数据 |

### 2.3 权限校验实现方式

权限校验采用两种方式结合：

1. **Controller层注解校验**（SecurityConfig:32启用方法级安全）
   ```java
   @PreAuthorize("hasAnyRole('ADMIN', 'REPAIR')")  // RepairController:53
   ```

2. **Service层业务逻辑校验**
   - 使用 `SecurityUtils.hasRole()` 或 `SecurityUtils.isAdmin()` 检查角色
   - 比较 `currentUserId` 与工单的 `userId` 或 `handlerId` 进行数据权限校验

---

## 3. 报修评价功能实现

### 3.1 数据库设计

**repair_feedback 表** (schema.sql:74-84)：
```sql
CREATE TABLE repair_feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL UNIQUE COMMENT '工单ID',  -- UNIQUE确保每个工单只能有一个评价
    user_id BIGINT NOT NULL COMMENT '评价人ID',
    rating TINYINT NOT NULL COMMENT '评分：1-5',
    content TEXT COMMENT '评价内容',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES repair_order(id),
    FOREIGN KEY (user_id) REFERENCES sys_user(id)
)
```

关键设计点：
- `order_id` 设置了 `UNIQUE` 约束，确保每个工单只能有一条评价记录
- `user_id` 记录评价人，用于后续校验

### 3.2 评价功能核心代码 (RepairService:143-171)

```java
@Transactional
public void submitFeedback(Long orderId, RepairFeedbackDTO dto) {
    RepairOrder order = orderMapper.selectById(orderId);
    if (order == null) {
        throw new BusinessException("工单不存在");
    }
    // 1. 检查工单状态必须为已完成
    if (order.getStatus() != 2) {
        throw new BusinessException("工单未完成，不能评价");
    }
    // 2. 检查评价人是否为工单创建者
    Long currentUserId = SecurityUtils.getCurrentUserId();
    if (!order.getUserId().equals(currentUserId)) {
        throw new BusinessException("只能评价自己的工单");
    }

    // 3. 检查是否已评价过
    RepairFeedback existing = feedbackMapper.selectOne(
            new LambdaQueryWrapper<RepairFeedback>().eq(RepairFeedback::getOrderId, orderId));
    if (existing != null) {
        throw new BusinessException("已经评价过了");
    }

    // 4. 创建评价记录
    RepairFeedback feedback = new RepairFeedback();
    feedback.setOrderId(orderId);
    feedback.setUserId(currentUserId);
    feedback.setRating(dto.getRating());
    feedback.setContent(dto.getContent());
    feedbackMapper.insert(feedback);
}
```

### 3.3 为什么只有工单创建者才能评价？

**设计理由分析**：

1. **业务合理性**
   - 评价应该反映实际报修用户的体验
   - 只有报修人才能真实了解维修质量和服务态度
   - 避免恶意评价或非相关人员的干扰

2. **代码实现的严谨性**
   - 三重保障机制：
     - 数据库层面：`user_id` 外键与工单 `user_id` 一致（业务逻辑保证）
     - 业务逻辑校验：`!order.getUserId().equals(currentUserId)`
     - 查询时关联：只有状态为2（已完成）的工单才加载评价信息

3. **角色隔离**
   - 维修人员不应评价自己的工作
   - 管理员不应干预用户评价
   - 保证评价的客观性和真实性

---

## 4. 设计模式与架构思想分析

### 4.1 分层架构（Controller-Service-Mapper）

#### 各层职责划分

**Controller 层 (RepairController)**
- **职责**：接收HTTP请求、参数校验、权限控制、响应封装
- **实现**：
  - 使用 `@RestController` 和 `@RequestMapping` 定义REST接口
  - 使用 `@Valid` 进行参数校验（RepairOrderDTO、RepairFeedbackDTO）
  - 使用 `@PreAuthorize` 进行方法级权限控制
  - 返回统一的 `Result<T>` 包装对象
- **数据流向**：HTTP请求 → DTO对象 → Service层

**Service 层 (RepairService)**
- **职责**：业务逻辑处理、状态流转控制、权限二次校验、事务管理
- **实现**：
  - 使用 `@Service` 标注服务类
  - 使用 `@Transactional` 管理事务（如 createOrder、assignOrder 等）
  - 业务逻辑校验（状态检查、权限检查）
  - 调用 Mapper 层进行数据持久化
- **数据流向**：DTO → Entity → Mapper层

**Mapper 层 (RepairOrderMapper)**
- **职责**：数据访问、SQL查询
- **实现**：
  - 继承 `BaseMapper<RepairOrder>` 获得 MyBatis-Plus 基础CRUD能力
  - 使用 `@Select` 注解编写自定义SQL
  - 使用动态SQL（`<script>`标签）处理复杂查询
- **数据流向**：Entity ↔ 数据库

### 4.2 权限校验设计模式

#### 1. 安全工具类模式 (SecurityUtils)
```java
public class SecurityUtils {
    public static UserPrincipal getCurrentUser() { ... }
    public static Long getCurrentUserId() { ... }
    public static boolean hasRole(String... roles) { ... }
    public static boolean isAdmin() { ... }
}
```
- **模式**：工具类模式（Utility Class Pattern）
- **特点**：静态方法封装安全上下文访问，统一入口，便于复用

#### 2. 双重校验模式
- **Controller层**：注解驱动的声明式权限控制（@PreAuthorize）
- **Service层**：编程式的业务逻辑权限校验
- **优点**：双重保障，防止绕过Controller层的直接调用

#### 3. 基于角色的访问控制 (RBAC)
- 角色定义：ADMIN、STUDENT、REPAIR 等
- 权限分配：通过 `@PreAuthorize("hasRole('ADMIN')")` 或 `SecurityUtils.hasRole()`
- 数据权限：结合用户ID进行行级权限控制（如只能操作自己的工单）

### 4.3 状态流转设计

#### 1. 状态机思想（简化版）
虽然没有使用完整的状态机框架，但代码中体现了状态机的核心思想：

```java
// 状态前置条件检查
if (order.getStatus() != 0) {
    throw new BusinessException("工单状态不允许分配");
}

// 状态转换
order.setStatus(1);
order.setAssignTime(LocalDateTime.now());
```

#### 2. 防御性编程
- 每次状态变更前都检查当前状态是否合法
- 防止非法的状态跳转（如已完成的工单不能再取消）

#### 3. 时间戳记录
每个关键状态变更都记录时间：
- `createTime`：创建时间（自动生成）
- `assignTime`：分配时间（assignOrder 时设置）
- `completeTime`：完成时间（completeOrder 时设置）

### 4.4 Spring Security 集成

**SecurityConfig.java** 中的关键配置：

1. **无状态会话管理**
   ```java
   .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   ```
   - 不使用 Session，完全依赖 JWT Token

2. **JWT 过滤器**
   ```java
   .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
   ```
   - 在标准认证过滤器之前添加 JWT 认证过滤器

3. **方法级安全启用**
   ```java
   @EnableMethodSecurity  // 启用 @PreAuthorize 等注解
   ```

4. **异常处理**
   - `authenticationEntryPoint`：处理未认证（401）
   - `accessDeniedHandler`：处理权限不足（403）

### 4.5 MyBatis-Plus 应用

1. **BaseMapper 继承**：获得基础 CRUD 能力
2. **LambdaQueryWrapper**：类型安全的查询条件构建
3. **分页插件**：`IPage<RepairOrder>` 自动处理分页
4. **自定义 SQL**：使用 `@Select` + 动态 SQL 处理复杂查询

### 4.6 DTO 与 Entity 分离

- **RepairOrderDTO**：用于接收前端请求，包含验证注解
- **RepairOrder**：数据库实体，对应表结构
- **RepairFeedbackDTO**：评价请求 DTO
- **RepairFeedback**：评价实体
- **优点**：接口契约与数据模型解耦，便于演进

---

## 5. 技术栈与依赖特性应用

### 5.1 Spring Boot 3.2 特性

1. **构造器注入**（通过 Lombok 的 `@RequiredArgsConstructor`）
   ```java
   @RequiredArgsConstructor
   public class RepairService {
       private final RepairOrderMapper orderMapper;  // 自动注入
   }
   ```

2. **声明式事务** `@Transactional`
   - 确保多个数据库操作的原子性

3. **验证注解** `@Valid`、`@NotNull`、`@NotBlank`、`@Min`、`@Max`
   - 在 Controller 层自动验证请求参数

### 5.2 Spring Security 特性

1. **方法级安全** `@EnableMethodSecurity` + `@PreAuthorize`
2. **SecurityContext 访问** `SecurityContextHolder.getContext().getAuthentication()`
3. **密码编码** `BCryptPasswordEncoder`（SecurityConfig:101-103）

### 5.3 MyBatis-Plus 特性

1. **通用 Mapper** `BaseMapper<T>`
2. **分页插件** `IPage<T>`
3. **Lambda 表达式查询** `LambdaQueryWrapper<T>`
4. **动态 SQL** `<script>` + `<if>` 标签
5. **自动字段填充**（虽然代码中未显式配置，但表结构有 `update_time`）

---

## 6. 数据流向总结

### 6.1 创建工单流程

```
HTTP POST /api/repairs
        ↓
RepairController.createOrder()
        ↓ (参数校验 @Valid)
RepairService.createOrder()
        ↓ (设置 userId、status=0、生成 orderNo)
RepairOrderMapper.insert()
        ↓
数据库 INSERT repair_order
```

### 6.2 查询工单列表流程

```
HTTP GET /api/repairs
        ↓
RepairController.getOrders()
        ↓ (权限判断：非管理员只能看自己的)
RepairService.getOrders()
        ↓
RepairOrderMapper.selectOrderPage()
        ↓ (LEFT JOIN 用户、类型、处理人表)
数据库 SELECT
        ↓
RepairService：如果状态=2，加载评价信息
        ↓
PageResult<RepairOrder>
        ↓
Result.success()
```

---

## 7. 总结

该报修模块的设计特点：

1. **清晰的分层架构**：Controller-Service-Mapper 职责明确
2. **完善的权限控制**：双重校验（注解 + 业务逻辑）+ RBAC + 数据权限
3. **严谨的状态管理**：每个状态变更都有前置条件检查
4. **实用的评价机制**：只有工单创建者可评价，确保评价真实性
5. **良好的技术选型**：Spring Boot 3.2 + Spring Security + MyBatis-Plus 的经典组合
6. **规范的代码风格**：使用 Lombok 简化代码，统一异常处理，统一响应格式
