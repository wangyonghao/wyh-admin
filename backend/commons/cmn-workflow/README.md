# cmn-workflow

审批流基础能力（Warm-Flow 封装）。业务模块只依赖 **core 门面与 SPI**，不要直接改引擎状态。

设计依据：[`docs/product/基础模块/cmn-workflow 设计文档.md`](../../../docs/product/基础模块/cmn-workflow%20设计文档.md)

## 模块怎么引

| 角色 | 依赖 |
|------|------|
| 业务 / BC 模块（发起审批、收回调） | `cmn-workflow-core` |
| 启动装配（`start`） | `cmn-workflow-web`（已传递 core） |

```xml
<dependency>
  <groupId>top.wyhao</groupId>
  <artifactId>cmn-workflow-core</artifactId>
</dependency>
```

根包：`top.wyhao.cmn.workflow`。

宿主须提供（缺一则启动失败）：

- `WorkflowUserContext`
- `WorkflowTenantContext`
- `WorkflowOrgProvider`

本仓库已在 `admin-system` 的 `WorkflowSpiConfiguration` 接入 Sa-Token / 租户。业务模块一般**不用**再实现这三项，只需实现业务处理器。

## 业务侧接入步骤

### 1. 实现 `WorkflowBizHandler`

每个可审批业务类型一个 Bean；`businessType()` 全局唯一（重复则启动失败）。

```java
@Component
public class LeaveWorkflowHandler implements WorkflowBizHandler {

    @Override
    public String businessType() {
        return "leave";
    }

    @Override
    public String displayName() {
        return "请假审批";
    }

    @Override
    public List<VariableDef> variables() {
        return List.of(
                new VariableDef("days", VariableType.NUMBER, true, "请假天数"),
                new VariableDef("reason", VariableType.STRING, false, "事由"));
    }

    @Override
    public void onSubmitted(WorkflowContext ctx) {
        // 同事务：更新业务单为「审批中」；禁止远程调用 / 开新事务
    }

    @Override
    public void onApproved(WorkflowContext ctx) {
        // 流程最终通过
    }

    @Override
    public void onRejected(WorkflowContext ctx) { /* 退回发起人 */ }

    @Override
    public void onRevoked(WorkflowContext ctx) { /* 发起人撤销 */ }

    @Override
    public void onTerminated(WorkflowContext ctx) { /* 终止 */ }
}
```

约束：

- `initiator` 是保留变量，由门面写入，调用方禁止传入。
- 发起 / 提交 / 审批时会按 `variables()` 校验类型与必填。
- 回调与引擎写操作在同一事务：回调失败则整笔回滚。

### 2. 绑定流程编码

管理员在设计器发布流程后，将该业务类型绑到 `flowCode`（绑定的是编码，发起时用当前已发布版本）：

```http
PUT /api/workflow/bindings/leave
Content-Type: application/json

{ "flowCode": "leave_flow" }
```

或注入 `WorkflowDefinitionService#bind(businessType, flowCode)`（需 `BIND` 权限）。

未绑定则 `start` 抛 `WF_NOT_BOUND`。

### 3. 保存单据时发起

通用 HTTP **不提供** `start`。在业务 Service 保存成功后调门面：

```java
@Service
@RequiredArgsConstructor
public class LeaveAppService {

    private final WorkflowService workflowService;

    @Transactional(rollbackFor = Exception.class)
    public void submitLeave(LeaveCreateCmd cmd) {
        Leave leave = leaveRepository.save(...); // businessId 最长 40

        workflowService.start(new StartCommand(
                "leave",
                String.valueOf(leave.getId()),
                "请假-" + leave.getId(),
                Map.of("days", leave.getDays(), "reason", leave.getReason())));
    }
}
```

说明：

- 操作人、租户一律取自上下文，不要往命令里塞 userId / tenantId。
- 同一租户 + 业务类型 + 业务 ID，进行中实例（`RUNNING` / `REJECTED` / `REVOKED`）只能有一个；重复发起会失败（`WF_DUPLICATE_INSTANCE`）。
- 退回 / 撤销后修改单据，再调 `submit(TaskCommand)` 重新提交（不是再次 `start`）。

### 4. 审批与查询（前端 / 管理端）

门面也可注入使用；默认走 Web：

| 能力 | 路径 / 门面 |
|------|-------------|
| 待办 / 已办 | `GET /api/workflow/tasks/todo`、`/done` → `WorkflowQueryService` |
| 通过 / 驳回 / 再提交 | `POST .../tasks/{taskId}/approve|reject|submit` |
| 转办 / 委派 | `POST .../tasks/{taskId}/transfer|delegate` |
| 撤销 / 拿回 / 终止 | `POST .../instances/{type}/{bizId}/revoke|take-back|terminate` |
| 审批历史 | `GET .../instances/{type}/{bizId}/history` |
| 发布定义 | `POST /api/workflow/definitions/{id}/publish` |

状态与回调对应关系见设计文档第 6 节。

### 5. 提交后副作用

若需要发通知、写审计等**事务外**动作，监听 `WorkflowEvent`，并用 `@TransactionalEventListener(phase = AFTER_COMMIT)`。首版事件不持久化，宕机可能丢失。

```java
@Component
public class LeaveWorkflowListener {

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onEvent(WorkflowEvent event) {
        if (!"leave".equals(event.businessType())) {
            return;
        }
        // 新开事务写库时自行加 @Transactional(propagation = REQUIRES_NEW)
    }
}
```

## 禁止事项

1. **状态变更**只走 `WorkflowService`；模块外禁止调用 Warm-Flow 的 `skip` / `pass` / `terminate` 等变更 API（后续用 ArchUnit 约束）。
2. 禁止直接改 `flow_*` / `cmn_workflow_*` 表来“修状态”。
3. 回调内禁止远程调用、长耗时 IO、独立事务。
4. 不要依赖引擎自带办理类 HTTP；业务办理统一走 `/api/workflow/**`。

查询类引擎 API 可直用；有疑问优先用 `WorkflowQueryService`。

## 常见错误码

| 码 | 含义 |
|----|------|
| `WF_TENANT_MISSING` | 上下文无租户 |
| `WF_NOT_BOUND` | 业务类型未绑定流程 |
| `WF_DUPLICATE_INSTANCE` | 单据已有进行中实例 |
| `WF_TASK_CHANGED` | 任务已被处理 |
| `WF_FORBIDDEN` | 无权操作 |
| `WF_VARIABLE_INVALID` | 变量缺失或类型错误 |
| `WF_DEFINITION_INVALID` | 流程校验失败 |
| `WF_FLOW_IN_USE` | 流程已绑定，禁止停用/删除 |

## 目录速览

```
cmn-workflow/
├── cmn-workflow-core   # api / spi / service / definition / engine / persistence
├── cmn-workflow-web    # REST、设计器集成
└── README.md
```

更完整的规则、事务与发布校验见产品设计文档；决策见 [`docs/adr/cmn-workflow 决策记录.md`](../../../docs/adr/cmn-workflow%20决策记录.md)。
