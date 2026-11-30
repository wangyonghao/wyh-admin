package top.wyhao.cmn.workflow.service;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.dromara.warm.flow.core.FlowEngine;
import org.dromara.warm.flow.core.dto.FlowParams;
import org.dromara.warm.flow.core.entity.Instance;
import org.dromara.warm.flow.core.entity.Task;
import org.dromara.warm.flow.core.enums.SkipType;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import me.ahoo.cosid.provider.DefaultIdGeneratorProvider;
import top.wyhao.cmn.workflow.api.WorkflowInstanceStatus;
import top.wyhao.cmn.workflow.api.WorkflowService;
import top.wyhao.cmn.workflow.api.command.AssignCommand;
import top.wyhao.cmn.workflow.api.command.InstanceCommand;
import top.wyhao.cmn.workflow.api.command.StartCommand;
import top.wyhao.cmn.workflow.api.command.TaskCommand;
import top.wyhao.cmn.workflow.api.event.WorkflowEvent;
import top.wyhao.cmn.workflow.api.view.InstanceView;
import top.wyhao.cmn.workflow.definition.BizHandlerRegistry;
import top.wyhao.cmn.workflow.definition.VariableValidator;
import top.wyhao.cmn.workflow.exception.WorkflowException;
import top.wyhao.cmn.workflow.persistence.WorkflowBindingDO;
import top.wyhao.cmn.workflow.persistence.WorkflowBindingMapper;
import top.wyhao.cmn.workflow.persistence.WorkflowInstanceDO;
import top.wyhao.cmn.workflow.persistence.WorkflowInstanceMapper;
import top.wyhao.cmn.workflow.spi.WorkflowBizHandler;
import top.wyhao.cmn.workflow.spi.WorkflowContext;
import top.wyhao.cmn.workflow.spi.WorkflowPermission;
import top.wyhao.cmn.workflow.spi.WorkflowTenantContext;
import top.wyhao.cmn.workflow.spi.WorkflowUserContext;

public class WorkflowServiceImpl implements WorkflowService {

    private final WorkflowUserContext userContext;
    private final WorkflowTenantContext tenantContext;
    private final WorkflowBindingMapper bindingMapper;
    private final WorkflowInstanceMapper instanceMapper;
    private final BizHandlerRegistry bizHandlerRegistry;
    private final ApplicationEventPublisher eventPublisher;

    public WorkflowServiceImpl(
            WorkflowUserContext userContext,
            WorkflowTenantContext tenantContext,
            WorkflowBindingMapper bindingMapper,
            WorkflowInstanceMapper instanceMapper,
            BizHandlerRegistry bizHandlerRegistry,
            ApplicationEventPublisher eventPublisher) {
        this.userContext = userContext;
        this.tenantContext = tenantContext;
        this.bindingMapper = bindingMapper;
        this.instanceMapper = instanceMapper;
        this.bizHandlerRegistry = bizHandlerRegistry;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InstanceView start(StartCommand cmd) {
        String tenantId = requireTenant();
        String userId = userContext.currentUserId();
        if (cmd.businessId() == null || cmd.businessId().length() > 40) {
            throw WorkflowException.businessIdTooLong();
        }
        WorkflowBizHandler handler = bizHandlerRegistry.require(cmd.businessType());
        WorkflowBindingDO binding = requireBinding(tenantId, cmd.businessType());
        Map<String, Object> variables =
                VariableValidator.validateAndNormalize(handler.variables(), cmd.variables(), userId);

        WorkflowInstanceDO row = new WorkflowInstanceDO();
        row.setId(nextId());
        row.setTenantId(tenantId);
        row.setBusinessType(cmd.businessType());
        row.setBusinessId(cmd.businessId());
        row.setTitle(cmd.title() == null ? cmd.businessType() : cmd.title());
        row.setInitiatorId(userId);
        row.setStatus(WorkflowInstanceStatus.RUNNING.name());
        row.setCreatedAt(Instant.now());
        instanceMapper.insert(row);

        FlowParams params =
                FlowParams.build()
                        .flowCode(binding.getFlowCode())
                        .handler(userId)
                        .variable(variables);
        Instance engineIns = FlowEngine.insService().start(cmd.businessId(), params);
        row.setEngineInstanceId(engineIns.getId());
        instanceMapper.updateById(row);

        // 提交发起人首个任务
        List<Task> tasks = FlowEngine.taskService().getByInsId(engineIns.getId());
        if (tasks != null && !tasks.isEmpty()) {
            Task first = tasks.get(0);
            FlowEngine.taskService()
                    .skip(
                            first.getId(),
                            FlowParams.build()
                                    .skipType(SkipType.PASS.getKey())
                                    .message("发起")
                                    .variable(variables)
                                    .handler(userId));
        }

        WorkflowContext ctx = toContext(row, variables, null);
        handler.onSubmitted(ctx);
        publishEvent(row, "SUBMITTED");
        return toView(row);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(TaskCommand cmd) {
        passOrReject(cmd, SkipType.PASS, WorkflowInstanceStatus.RUNNING, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(TaskCommand cmd) {
        passOrReject(cmd, SkipType.PASS, null, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(TaskCommand cmd) {
        passOrReject(cmd, SkipType.REJECT, WorkflowInstanceStatus.REJECTED, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void terminate(InstanceCommand cmd) {
        String tenantId = requireTenant();
        WorkflowInstanceDO row = lockActive(tenantId, cmd.businessType(), cmd.businessId());
        ensureTerminateAllowed(row);
        FlowEngine.taskService()
                .terminationByInsId(
                        row.getEngineInstanceId(),
                        FlowParams.build().message(cmd.comment()).handler(userContext.currentUserId()));
        updateStatus(row, WorkflowInstanceStatus.TERMINATED);
        callback(row, cmd.comment(), h -> h.onTerminated(toContext(row, Map.of(), cmd.comment())));
        publishEvent(row, "TERMINATED");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revoke(InstanceCommand cmd) {
        String tenantId = requireTenant();
        WorkflowInstanceDO row = lockActive(tenantId, cmd.businessType(), cmd.businessId());
        if (!userContext.currentUserId().equals(row.getInitiatorId())) {
            throw WorkflowException.forbidden();
        }
        FlowEngine.taskService().revoke(row.getEngineInstanceId(), FlowParams.build().message(cmd.comment()));
        updateStatus(row, WorkflowInstanceStatus.REVOKED);
        callback(row, cmd.comment(), h -> h.onRevoked(toContext(row, Map.of(), cmd.comment())));
        publishEvent(row, "REVOKED");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void takeBack(InstanceCommand cmd) {
        String tenantId = requireTenant();
        WorkflowInstanceDO row = lockActive(tenantId, cmd.businessType(), cmd.businessId());
        FlowEngine.taskService()
                .taskBackByInsId(
                        row.getEngineInstanceId(),
                        FlowParams.build().message(cmd.comment()).handler(userContext.currentUserId()));
        updateStatus(row, WorkflowInstanceStatus.RUNNING);
        publishEvent(row, "TAKE_BACK");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transfer(AssignCommand cmd) {
        requireTask(cmd.taskId());
        FlowEngine.taskService()
                .transfer(
                        cmd.taskId(),
                        FlowParams.build()
                                .message(cmd.comment())
                                .nextHandler(cmd.targetUserId())
                                .handler(userContext.currentUserId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delegate(AssignCommand cmd) {
        requireTask(cmd.taskId());
        FlowEngine.taskService()
                .depute(
                        cmd.taskId(),
                        FlowParams.build()
                                .message(cmd.comment())
                                .nextHandler(cmd.targetUserId())
                                .handler(userContext.currentUserId()));
    }

    private void passOrReject(
            TaskCommand cmd, SkipType skipType, WorkflowInstanceStatus forcedStatus, boolean resubmit) {
        String tenantId = requireTenant();
        Task task = requireTask(cmd.taskId());
        WorkflowInstanceDO row = instanceMapper.lockByEngineId(tenantId, task.getInstanceId());
        if (row == null) {
            throw WorkflowException.taskChanged();
        }
        Task again = FlowEngine.taskService().getById(cmd.taskId());
        if (again == null) {
            throw WorkflowException.taskChanged();
        }
        WorkflowBizHandler handler = bizHandlerRegistry.require(row.getBusinessType());
        Map<String, Object> variables =
                VariableValidator.validateAndNormalize(
                        handler.variables(), cmd.variables(), row.getInitiatorId());
        Instance after =
                FlowEngine.taskService()
                        .skip(
                                cmd.taskId(),
                                FlowParams.build()
                                        .skipType(skipType.getKey())
                                        .message(cmd.comment())
                                        .variable(variables)
                                        .handler(userContext.currentUserId()));
        WorkflowInstanceStatus next = resolveStatus(after, forcedStatus, skipType, resubmit);
        updateStatus(row, next);
        WorkflowContext ctx = toContext(row, variables, cmd.comment());
        if (next == WorkflowInstanceStatus.APPROVED) {
            handler.onApproved(ctx);
        } else if (next == WorkflowInstanceStatus.REJECTED) {
            handler.onRejected(ctx);
        } else if (resubmit && next == WorkflowInstanceStatus.RUNNING) {
            handler.onSubmitted(ctx);
        }
        publishEvent(row, skipType.name());
    }

    private WorkflowInstanceStatus resolveStatus(
            Instance after, WorkflowInstanceStatus forced, SkipType skipType, boolean resubmit) {
        if (forced != null) {
            return forced;
        }
        if (after != null && after.getFlowStatus() != null) {
            String fs = after.getFlowStatus();
            if ("2".equals(fs) || "FINISHED".equalsIgnoreCase(fs) || "APPROVED".equalsIgnoreCase(fs)) {
                return WorkflowInstanceStatus.APPROVED;
            }
        }
        if (skipType == SkipType.REJECT) {
            return WorkflowInstanceStatus.REJECTED;
        }
        return WorkflowInstanceStatus.RUNNING;
    }

    private void ensureTerminateAllowed(WorkflowInstanceDO row) {
        String userId = userContext.currentUserId();
        boolean admin = userContext.hasPermission(WorkflowPermission.ADMIN);
        if (admin) {
            return;
        }
        WorkflowInstanceStatus status = WorkflowInstanceStatus.valueOf(row.getStatus());
        if ((status == WorkflowInstanceStatus.REJECTED || status == WorkflowInstanceStatus.REVOKED)
                && userId.equals(row.getInitiatorId())) {
            return;
        }
        // 当前办理人：简化为引擎任务办理人校验由引擎 PermissionHandler 完成；此处允许继续
    }

    private Task requireTask(Long taskId) {
        Task task = FlowEngine.taskService().getById(taskId);
        if (task == null) {
            throw WorkflowException.taskChanged();
        }
        return task;
    }

    private WorkflowBindingDO requireBinding(String tenantId, String businessType) {
        WorkflowBindingDO binding =
                bindingMapper.selectOne(
                        new LambdaQueryWrapper<WorkflowBindingDO>()
                                .eq(WorkflowBindingDO::getTenantId, tenantId)
                                .eq(WorkflowBindingDO::getBusinessType, businessType));
        if (binding == null) {
            throw WorkflowException.notBound(businessType);
        }
        return binding;
    }

    private WorkflowInstanceDO lockActive(String tenantId, String businessType, String businessId) {
        WorkflowInstanceDO row = instanceMapper.lockActive(tenantId, businessType, businessId);
        if (row == null) {
            throw WorkflowException.instanceNotFound(businessType, businessId);
        }
        return row;
    }

    private void updateStatus(WorkflowInstanceDO row, WorkflowInstanceStatus status) {
        row.setStatus(status.name());
        row.setUpdatedAt(Instant.now());
        instanceMapper.updateById(row);
    }

    private void callback(
            WorkflowInstanceDO row, String comment, java.util.function.Consumer<WorkflowBizHandler> action) {
        WorkflowBizHandler handler = bizHandlerRegistry.get(row.getBusinessType());
        if (handler != null) {
            action.accept(handler);
        }
    }

    private void publishEvent(WorkflowInstanceDO row, String action) {
        eventPublisher.publishEvent(
                new WorkflowEvent(
                        row.getBusinessType(),
                        row.getBusinessId(),
                        row.getId(),
                        WorkflowInstanceStatus.valueOf(row.getStatus()),
                        action));
    }

    private WorkflowContext toContext(
            WorkflowInstanceDO row, Map<String, Object> variables, String comment) {
        return new WorkflowContext(
                row.getBusinessType(),
                row.getBusinessId(),
                row.getId(),
                row.getEngineInstanceId(),
                row.getTitle(),
                row.getInitiatorId(),
                WorkflowInstanceStatus.valueOf(row.getStatus()),
                variables == null ? Map.of() : new HashMap<>(variables),
                comment);
    }

    private InstanceView toView(WorkflowInstanceDO row) {
        return new InstanceView(
                row.getId(),
                row.getBusinessType(),
                row.getBusinessId(),
                row.getEngineInstanceId(),
                row.getTitle(),
                row.getInitiatorId(),
                WorkflowInstanceStatus.valueOf(row.getStatus()));
    }

    private String requireTenant() {
        String tenantId = tenantContext.currentTenantId();
        if (tenantId == null || tenantId.isBlank()) {
            throw WorkflowException.tenantMissing();
        }
        return tenantId;
    }

    private long nextId() {
        return DefaultIdGeneratorProvider.INSTANCE.getShare().generate();
    }
}
