# cmn-workflow 设计文档（v0.2）

日期：2026-11-26
变更：数据库版本管理由 Flyway 改为 Liquibase。

## 1. 范围

为单体应用提供审批流基础能力：流程设计与发布、业务绑定、审批操作、待办查询、业务状态回调、多租户隔离。

首版不做：加减签、抄送、任意节点跳转、消息通知、动态表单。

技术基线：Spring Boot 3.5.16、JDK 21、MyBatis-Plus、PostgreSQL、Warm-Flow 1.8.9、Liquibase 4.x。

标注【补充】的内容是设计阶段新增的内容，评审时需确认。标注【待验证】的内容需在编码前通过源码或原型确认。

## 2. 模块结构

```
cmn-workflow                      (pom)
├── cmn-workflow-core
│   ├── src/main/java/com/wyhzz/cmn/workflow
│   │   ├── api          门面接口、命令、视图对象、事件
│   │   ├── spi          业务处理器、用户、租户、组织接口
│   │   ├── service      门面实现
│   │   ├── definition   发布、绑定、校验、租户模板复制
│   │   ├── engine       Warm-Flow 适配、SpEL 受限求值
│   │   ├── persistence  实体、Mapper
│   │   └── autoconfigure
│   └── src/main/resources/db/changelog/workflow
└── cmn-workflow-web
    └── src/main/java/com/wyhzz/cmn/workflow/web
        ├── controller   审批、绑定、发布接口
        ├── security     权限拦截
        └── designer     设计器集成、办理人选择
```

依赖方向：业务模块 → core；启动模块 → web → core。core 不依赖任何业务模块。

## 3. 依赖

版本在父工程统一管理：

```xml
<properties>
    <java.version>21</java.version>
    <spring-boot.version>3.5.16</spring-boot.version>
    <warm-flow.version>1.8.9</warm-flow.version>
    <!-- 与父工程及 Warm-Flow 实际传递版本对齐 -->
    <mybatis-plus.version>按依赖树确定</mybatis-plus.version>
</properties>
```

| 模块 | 依赖 |
|---|---|
| core | org.dromara.warm:warm-flow-mybatis-plus-sb3-starter |
| core | com.baomidou:mybatis-plus-spring-boot3-starter |
| core | com.baomidou:mybatis-plus-jsqlparser（租户插件） |
| core | org.postgresql:postgresql（runtime） |
| core | org.liquibase:liquibase-core（版本由 Spring Boot 管理） |
| web | cmn-workflow-core、spring-boot-starter-web、spring-boot-starter-validation |
| web | org.dromara.warm:warm-flow-plugin-ui-sb-web |
| test | spring-boot-starter-test、Testcontainers PostgreSQL、ArchUnit |

- 不手动覆盖 Liquibase 版本。5.x 许可证已改为 FSL，升级前需评审。
- Spring Boot 3.x 开源支持已结束，需评估商业支持或安排升级。
- 自动配置通过 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 注册。

## 4. 核心接口

### 4.1 门面

```java
public interface WorkflowService {
    InstanceView start(StartCommand cmd);     // 创建实例并提交发起人节点
    void submit(TaskCommand cmd);             // 退回、撤销后重新提交
    void approve(TaskCommand cmd);
    void reject(TaskCommand cmd);             // 退回发起人
    void terminate(InstanceCommand cmd);
    void revoke(InstanceCommand cmd);         // 发起人撤销
    void takeBack(InstanceCommand cmd);       // 审批人拿回
    void transfer(AssignCommand cmd);         // 转办
    void delegate(AssignCommand cmd);         // 委派
}

public interface WorkflowQueryService {
    PageResult<TaskView> todo(TaskQuery query);
    PageResult<TaskView> done(TaskQuery query);
    List<HistoryView> history(String businessType, String businessId);
}

public record StartCommand(String businessType, String businessId,
                           String title, Map<String, Object> variables) {}
public record TaskCommand(Long taskId, String comment,
                          Map<String, Object> variables) {}
public record InstanceCommand(String businessType, String businessId, String comment) {}
public record AssignCommand(Long taskId, String targetUserId, String comment) {}
```

操作人和租户一律取自上下文接口，不接受调用方传入。`businessId` 最长 40 个字符（以引擎表字段长度为准）。

### 4.2 业务处理器

```java
public interface WorkflowBizHandler {
    String businessType();                    // 全局唯一
    String displayName();
    List<VariableDef> variables();

    default void onSubmitted(WorkflowContext ctx) {}
    default void onApproved(WorkflowContext ctx) {}   // 流程最终通过
    default void onRejected(WorkflowContext ctx) {}
    default void onRevoked(WorkflowContext ctx) {}
    default void onTerminated(WorkflowContext ctx) {}
}

public record VariableDef(String name, VariableType type,
                          boolean required, String description) {}
public enum VariableType { STRING, NUMBER, BOOLEAN, LIST }
```

- 启动时检查 businessType 是否重复，重复则启动失败。
- 发起、提交、审批时校验变量类型和必填项。
- `initiator` 为保留变量，由模块写入。

### 4.3 外部实现接口

```java
public interface WorkflowUserContext {
    String currentUserId();
    List<String> currentPermissions();   // user:1、role:2、dept:3、leader:3
    boolean hasPermission(WorkflowPermission permission);
}

public interface WorkflowTenantContext {
    String currentTenantId();
    <T> T runAs(String tenantId, Supplier<T> action);   // 模板复制用
}

public interface WorkflowOrgProvider {
    List<String> handlerTypes();                        // 用户、角色、部门等
    PageResult<HandlerOption> search(HandlerQuery query);
}

public enum WorkflowPermission { DESIGN, PUBLISH, BIND, ADMIN, TENANT_PROVISION }
```

缺少任一接口实现时启动失败，不提供放行式默认实现。

### 4.4 与引擎的适配

| Warm-Flow 扩展点 | 实现方式 |
|---|---|
| PermissionHandler | 委托 WorkflowUserContext |
| HandlerSelectService（web） | 委托 WorkflowOrgProvider【待验证接口签名】 |
| 条件表达式策略 | 覆盖内置 SpEL 策略 |

## 5. 数据模型

### 5.1 Liquibase 组织方式

```
cmn-workflow-core/src/main/resources/db/changelog/workflow/
├── cmn-workflow-changelog.yaml
├── 001-warm-flow-1.8.9.sql
└── 002-cmn-workflow.sql
```

模块入口 `cmn-workflow-changelog.yaml`：

```yaml
databaseChangeLog:
  - include:
      file: db/changelog/workflow/001-warm-flow-1.8.9.sql
  - include:
      file: db/changelog/workflow/002-cmn-workflow.sql
```

宿主工程 `db/changelog/db.changelog-master.yaml`：

```yaml
databaseChangeLog:
  - include:
      file: db/changelog/workflow/cmn-workflow-changelog.yaml
```

宿主工程 `application.yml`：

```yaml
spring:
  liquibase:
    change-log: classpath:db/changelog/db.changelog-master.yaml
```

约定：

- 使用 formatted SQL，便于编写 PostgreSQL 部分索引。
- 每个 SQL 文件固定 `logicalFilePath`，避免路径变化导致变更集被重复识别。
- 已执行的变更集不得修改，变更一律新增。
- 引擎升级时，把官方升级脚本作为新文件追加。
- 已手工建过表的环境，需先用 `changelog-sync` 或前置条件做基线处理。

### 5.2 引擎表

引擎自带 7 张表：flow_definition、flow_node、flow_skip、flow_instance、flow_task、flow_his_task、flow_user。

`001-warm-flow-1.8.9.sql` 开头如下，其后放入与版本匹配的官方 PostgreSQL 全量脚本【待验证脚本能否被 Liquibase 正确分句】：

```sql
--liquibase formatted sql logicalFilePath:cmn-workflow/001-warm-flow
--changeset wyhzz:warm-flow-1.8.9-init
```

引擎表脚本不附带回滚语句，需要回滚时单独编写。

### 5.3 模块表（002-cmn-workflow.sql）

```sql
--liquibase formatted sql logicalFilePath:cmn-workflow/002-cmn-workflow

--changeset wyhzz:cmn-wf-binding
CREATE TABLE cmn_workflow_binding (
    id            bigint       PRIMARY KEY,
    tenant_id     varchar(40)  NOT NULL,
    business_type varchar(64)  NOT NULL,
    flow_code     varchar(40)  NOT NULL,
    created_by    varchar(64)  NOT NULL,
    created_at    timestamptz  NOT NULL DEFAULT now(),
    updated_by    varchar(64),
    updated_at    timestamptz,
    CONSTRAINT uk_cmn_wf_binding UNIQUE (tenant_id, business_type)
);
CREATE INDEX idx_cmn_wf_binding_flow
    ON cmn_workflow_binding (tenant_id, flow_code);
--rollback DROP TABLE cmn_workflow_binding;

--changeset wyhzz:cmn-wf-instance
CREATE TABLE cmn_workflow_instance (
    id                 bigint       PRIMARY KEY,
    tenant_id          varchar(40)  NOT NULL,
    business_type      varchar(64)  NOT NULL,
    business_id        varchar(40)  NOT NULL,
    engine_instance_id bigint,
    title              varchar(200) NOT NULL,
    initiator_id       varchar(64)  NOT NULL,
    status             varchar(20)  NOT NULL,
    created_at         timestamptz  NOT NULL DEFAULT now(),
    updated_at         timestamptz,
    CONSTRAINT ck_cmn_wf_status CHECK
        (status IN ('RUNNING','REJECTED','REVOKED','APPROVED','TERMINATED'))
);
-- 退回和撤销的实例仍算进行中
CREATE UNIQUE INDEX uk_cmn_wf_active
    ON cmn_workflow_instance (tenant_id, business_type, business_id)
    WHERE status IN ('RUNNING','REJECTED','REVOKED');
CREATE UNIQUE INDEX uk_cmn_wf_engine
    ON cmn_workflow_instance (tenant_id, engine_instance_id);
--rollback DROP TABLE cmn_workflow_instance;

--changeset wyhzz:cmn-wf-audit
CREATE TABLE cmn_workflow_audit (
    id          bigint       PRIMARY KEY,
    tenant_id   varchar(40)  NOT NULL,
    action      varchar(32)  NOT NULL,   -- SAVE / PUBLISH / BIND / PROVISION
    target      varchar(128) NOT NULL,
    content     text,                    -- 定义快照与校验警告
    operator_id varchar(64)  NOT NULL,
    created_at  timestamptz  NOT NULL DEFAULT now()
);
--rollback DROP TABLE cmn_workflow_audit;
```

## 6. 状态与规则

| 操作 | 允许操作人 | 结果状态 | 回调 |
|---|---|---|---|
| start / submit | 发起人 | RUNNING | onSubmitted |
| approve（未结束） | 当前办理人 | RUNNING | 无 |
| approve（结束） | 当前办理人 | APPROVED | onApproved |
| reject | 当前办理人 | REJECTED | onRejected |
| revoke | 发起人 | REVOKED | onRevoked |
| takeBack | 刚办理过的审批人 | RUNNING | 无 |
| transfer / delegate | 当前办理人 | RUNNING | 无 |
| terminate | 当前办理人、管理员；退回/撤销后含发起人【补充】 | TERMINATED | onTerminated |

引擎操作对应关系：

| 门面 | Warm-Flow |
|---|---|
| start | InsService.start，随后办理首个任务 |
| approve / submit | TaskService.skip（PASS） |
| reject | TaskService.skip（REJECT，目标为发起人节点） |
| revoke | TaskService.revoke |
| takeBack | TaskService.taskBackByInsId |
| terminate | TaskService.terminationByInsId |
| transfer / delegate | TaskService.transfer / depute |

【待验证】

- 并行分支和会签中退回发起人时，其他待办是否全部清理。
- 拿回在并行网关下的行为。
- 管理员终止如何通过引擎权限校验。

## 7. 审批时序与事务

```mermaid
sequenceDiagram
    participant B as 调用方
    participant F as WorkflowService
    participant DB as PostgreSQL
    participant E as Warm-Flow
    participant H as 业务处理器
    B->>F: approve(cmd)
    Note over F,DB: 开启事务
    F->>E: 查询任务
    F->>DB: 锁定 cmn_workflow_instance 行
    F->>E: 复查任务并校验变量
    F->>E: skip(PASS)
    E->>DB: 更新引擎表
    F->>DB: 更新模块状态
    opt 流程结束
        F->>H: onApproved(ctx)
    end
    F->>F: 发布 WorkflowEvent
    Note over F,DB: 提交后监听器执行
```

- 门面方法使用 `@Transactional(rollbackFor = Exception.class)`。
- 变更操作先执行 `SELECT ... FOR UPDATE`，使同一实例串行处理，避免会签并发问题。加锁后必须复查任务仍然存在。
- 发起时先插入模块记录，由部分唯一索引拦截重复发起。
- 回调由门面直接调用，不依赖在线配置的监听器。回调内禁止远程调用和开启独立事务。
- 外部动作用 `@TransactionalEventListener(phase = AFTER_COMMIT)`。监听器要写库时需新开事务。
- 提交后事件不持久化，宕机可能丢失。首版接受该限制。
- 【待验证】引擎写操作与业务写操作处于同一 Spring 事务。

## 8. 流程发布与绑定

### 8.1 发布

设计器只负责保存草稿，发布统一走模块接口：校验 → 写审计 → `DefService.publish`。

设计器接口中的发布、删除、停用、导入等入口需拦截或套用同样校验【待验证接口清单】。

| 校验项 | 级别 |
|---|---|
| 开始节点只连接一个发起人节点，办理人为 `${initiator}` | 错误 |
| 内置条件引用未声明变量，或运算符与类型不匹配 | 错误 |
| 使用 SpEL | 警告 |
| SpEL 引用未声明变量 | 警告 |
| SpEL 含类型引用、构造对象、Bean 引用、赋值【补充】 | 错误 |
| 办理人表达式、票签比例、节点扩展中使用 SpEL【补充】 | 错误 |
| 在线配置监听器类或表达式【补充】 | 错误 |
| 含首版不支持的加减签、任意跳转配置 | 错误 |

已绑定的流程，需按绑定它的每个业务类型分别校验。未绑定的流程只做结构和安全校验。

### 8.2 绑定

- 绑定对象是流程编码，发起时使用其当前已发布版本。
- 只能绑定存在已发布版本且通过变量校验的流程。
- 已绑定的流程禁止停用或删除。
- 换绑和发布新版本不影响在途实例。
- 绑定与发布对同一 `租户 + flowCode` 使用 `pg_advisory_xact_lock` 串行化。

## 9. SpEL 安全

防线按顺序为：权限 → 发布校验 → 受限求值 → 审计。

1. DESIGN 与 PUBLISH 权限分开。
2. 发布时解析 SpEL 语法树做检查，不用字符串匹配。
3. 注册自定义条件策略覆盖内置实现：

```java
EvaluationContext context =
        SimpleEvaluationContext.forReadOnlyDataBinding().build();
variables.forEach(context::setVariable);
Boolean result = parser.parseExpression(expression)
                       .getValue(context, Boolean.class);
```

该上下文不支持类型引用、构造对象、Bean 引用和方法调用。

4. 办理人、票签、监听器等其他 SpEL 入口在运行时一并禁用。
5. 限制表达式长度。

【待验证，上线阻断项】

- 自定义策略能否可靠覆盖内置实现（类型标识、前缀、注册顺序）。
- 1.8.9 中全部 SpEL 入口清单。

启动时应自检恶意表达式确实被拒绝，否则启动失败。如果无法覆盖内置策略，重新评审“允许 SpEL”的决策。

## 10. 多租户

- 使用 MyBatis-Plus 的 TenantLineInnerInterceptor，字段 `tenant_id`，覆盖引擎表和模块表。
- 宿主已有 MybatisPlusInterceptor 时复用，不重复创建。
- 租户插件需排在分页插件之前，分页类型设为 PostgreSQL。
- 租户为空时抛异常。
- DATABASECHANGELOG、DATABASECHANGELOGLOCK 不含 `tenant_id`。如经 MyBatis 访问，需加入忽略表清单。
- 手写 SQL 和 `FOR UPDATE` 语句需单独做隔离测试。

模板复制 `provision(templateTenantId, targetTenantId)`：

1. 校验 TENANT_PROVISION 权限。
2. 在模板租户上下文导出已发布定义和绑定。
3. 在目标租户上下文导入、校验、发布、绑定。
4. 整体在一个事务内。目标租户已有同编码流程时拒绝，不覆盖。

## 11. Web 接口

| 方法 | 路径 | 权限 |
|---|---|---|
| GET | /api/workflow/tasks/todo、/api/workflow/tasks/done | 登录 |
| GET | /api/workflow/instances/{type}/{bizId}/history | 登录 + 数据可见性 |
| POST | /api/workflow/tasks/{taskId}/approve、reject、submit | 当前办理人 |
| POST | /api/workflow/tasks/{taskId}/transfer、delegate | 当前办理人 |
| POST | /api/workflow/instances/{type}/{bizId}/revoke、take-back、terminate | 见第 6 节 |
| GET | /api/workflow/business-types | BIND |
| PUT | /api/workflow/bindings/{type} | BIND |
| POST | /api/workflow/definitions/{id}/publish | PUBLISH |
| POST | /api/workflow/tenants/{tenantId}/provision | TENANT_PROVISION |

- 通用接口不提供 start，由业务模块在保存单据时调用门面。
- 审批历史默认仅发起人、参与人、管理员可见【补充】。
- `/warm-flow-ui/**` 仅放行静态资源。
- `/warm-flow/**` 要求登录并按接口授权，未列入清单的请求一律拒绝。
- 设计器的令牌传递方式需联调【待验证】。
- 关闭或拦截引擎自带的任何办理类 HTTP 入口。

## 12. 引擎直用约束

- 模块外允许调用引擎服务的查询方法。
- ArchUnit 禁止模块外调用变更方法，禁止直接依赖引擎 Mapper。查询方法使用白名单。
- 手写 SQL 修改 `flow_*` 表靠代码评审控制。

## 13. 错误码

| 错误码 | 含义 |
|---|---|
| WF_TENANT_MISSING | 缺少租户 |
| WF_NOT_BOUND | 业务类型未绑定流程 |
| WF_DUPLICATE_INSTANCE | 单据已有进行中实例 |
| WF_TASK_CHANGED | 任务已被处理 |
| WF_FORBIDDEN | 无权操作 |
| WF_VARIABLE_INVALID | 变量缺失或类型错误 |
| WF_DEFINITION_INVALID | 流程校验失败 |
| WF_FLOW_IN_USE | 流程已绑定，禁止停用或删除 |

## 14. 测试清单

- [ ] 发起、通过、退回、重新提交、终止
- [ ] 撤销、拿回、转办、委派
- [ ] 会签、票签，含并发审批和并行分支退回
- [ ] 回调异常时引擎表与业务表全部回滚
- [ ] 并发重复发起只成功一次
- [ ] 租户间读写隔离，含手写 SQL 和模板复制
- [ ] 绑定与发布的变量校验、并发场景
- [ ] SpEL 恶意表达式在所有入口被拒绝
- [ ] 设计器接口越权访问被拒绝
- [ ] ArchUnit 规则
- [ ] 空库执行 Liquibase 变更集成功，重复启动不重复执行
- [ ] 模块以 jar 方式被宿主引用时，changelog 能正确加载
- [ ] 模块自有表的回滚脚本可执行

数据库测试使用 Testcontainers PostgreSQL。

## 15. 实施顺序

1. **原型验证**：依赖兼容、Liquibase 与 PostgreSQL 脚本、事务、多租户、SpEL 覆盖、设计器鉴权。
2. 数据表、扩展接口、自动配置。
3. 审批门面、回调、查询。
4. 发布校验、绑定、模板复制。
5. Web 接口和设计器。
6. 安全与并发测试。