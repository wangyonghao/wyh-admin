package top.wyhao.cmn.workflow.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.dromara.warm.flow.core.FlowEngine;
import org.dromara.warm.flow.core.entity.HisTask;
import org.dromara.warm.flow.core.entity.Task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import top.wyhao.cmn.workflow.api.WorkflowQueryService;
import top.wyhao.cmn.workflow.api.query.TaskQuery;
import top.wyhao.cmn.workflow.api.view.HistoryView;
import top.wyhao.cmn.workflow.api.view.TaskView;
import top.wyhao.cmn.workflow.exception.WorkflowException;
import top.wyhao.cmn.workflow.persistence.WorkflowInstanceDO;
import top.wyhao.cmn.workflow.persistence.WorkflowInstanceMapper;
import top.wyhao.cmn.workflow.spi.WorkflowPermission;
import top.wyhao.cmn.workflow.spi.WorkflowTenantContext;
import top.wyhao.cmn.workflow.spi.WorkflowUserContext;
import top.wyhao.mybatis.query.PageResult;

public class WorkflowQueryServiceImpl implements WorkflowQueryService {

    private final WorkflowUserContext userContext;
    private final WorkflowTenantContext tenantContext;
    private final WorkflowInstanceMapper instanceMapper;

    public WorkflowQueryServiceImpl(
            WorkflowUserContext userContext,
            WorkflowTenantContext tenantContext,
            WorkflowInstanceMapper instanceMapper) {
        this.userContext = userContext;
        this.tenantContext = tenantContext;
        this.instanceMapper = instanceMapper;
    }

    @Override
    public PageResult<TaskView> todo(TaskQuery query) {
        requireTenant();
        Set<String> permissions = new HashSet<>(userContext.currentPermissions());
        List<Task> tasks = FlowEngine.taskService().list(FlowEngine.newTask());
        List<Task> mine = new ArrayList<>();
        if (tasks != null) {
            for (Task task : tasks) {
                List<String> flags = task.getPermissionList();
                if (flags == null || flags.isEmpty()) {
                    continue;
                }
                boolean match = flags.stream().anyMatch(permissions::contains);
                if (match) {
                    mine.add(task);
                }
            }
        }
        return pageViews(filterTasks(mine, query), query);
    }

    @Override
    public PageResult<TaskView> done(TaskQuery query) {
        requireTenant();
        List<HisTask> his =
                FlowEngine.hisTaskService()
                        .list(
                                FlowEngine.newHisTask()
                                        .setApprover(userContext.currentUserId()));
        List<TaskView> views = new ArrayList<>();
        if (his != null) {
            for (HisTask item : his) {
                WorkflowInstanceDO ins = findByEngineId(item.getInstanceId());
                if (ins == null) {
                    continue;
                }
                if (query.businessType() != null
                        && !query.businessType().equals(ins.getBusinessType())) {
                    continue;
                }
                views.add(
                        new TaskView(
                                item.getId(),
                                item.getInstanceId(),
                                ins.getBusinessType(),
                                ins.getBusinessId(),
                                ins.getTitle(),
                                item.getNodeCode(),
                                item.getNodeName(),
                                toInstant(item.getCreateTime())));
            }
        }
        return pageOf(views, query);
    }

    @Override
    public List<HistoryView> history(String businessType, String businessId) {
        String tenantId = requireTenant();
        WorkflowInstanceDO row =
                instanceMapper.selectOne(
                        new LambdaQueryWrapper<WorkflowInstanceDO>()
                                .eq(WorkflowInstanceDO::getTenantId, tenantId)
                                .eq(WorkflowInstanceDO::getBusinessType, businessType)
                                .eq(WorkflowInstanceDO::getBusinessId, businessId)
                                .orderByDesc(WorkflowInstanceDO::getCreatedAt)
                                .last("LIMIT 1"));
        if (row == null || row.getEngineInstanceId() == null) {
            return List.of();
        }
        ensureHistoryVisible(row);
        List<HisTask> his = FlowEngine.hisTaskService().getByInsId(row.getEngineInstanceId());
        List<HistoryView> result = new ArrayList<>();
        if (his != null) {
            for (HisTask item : his) {
                result.add(
                        new HistoryView(
                                item.getId(),
                                item.getNodeCode(),
                                item.getNodeName(),
                                item.getApprover(),
                                item.getSkipType(),
                                item.getMessage(),
                                toInstant(item.getCreateTime())));
            }
        }
        return result;
    }

    private void ensureHistoryVisible(WorkflowInstanceDO row) {
        String userId = userContext.currentUserId();
        if (userContext.hasPermission(WorkflowPermission.ADMIN)
                || userId.equals(row.getInitiatorId())) {
            return;
        }
        List<HisTask> his = FlowEngine.hisTaskService().getByInsId(row.getEngineInstanceId());
        boolean participated =
                his != null && his.stream().anyMatch(h -> userId.equals(h.getApprover()));
        if (!participated) {
            throw WorkflowException.forbidden();
        }
    }

    private List<Task> filterTasks(List<Task> tasks, TaskQuery query) {
        if (tasks == null) {
            return List.of();
        }
        List<Task> filtered = new ArrayList<>();
        for (Task task : tasks) {
            WorkflowInstanceDO ins = findByEngineId(task.getInstanceId());
            if (ins == null) {
                continue;
            }
            if (query.businessType() != null && !query.businessType().equals(ins.getBusinessType())) {
                continue;
            }
            if (query.keyword() != null
                    && !query.keyword().isBlank()
                    && ins.getTitle() != null
                    && !ins.getTitle().contains(query.keyword())) {
                continue;
            }
            filtered.add(task);
        }
        return filtered;
    }

    private PageResult<TaskView> pageViews(List<Task> tasks, TaskQuery query) {
        List<TaskView> views = new ArrayList<>();
        for (Task task : tasks) {
            WorkflowInstanceDO ins = findByEngineId(task.getInstanceId());
            if (ins == null) {
                continue;
            }
            views.add(
                    new TaskView(
                            task.getId(),
                            task.getInstanceId(),
                            ins.getBusinessType(),
                            ins.getBusinessId(),
                            ins.getTitle(),
                            task.getNodeCode(),
                            task.getNodeName(),
                            toInstant(task.getCreateTime())));
        }
        return pageOf(views, query);
    }

    private PageResult<TaskView> pageOf(List<TaskView> views, TaskQuery query) {
        return PageResult.of(query.page(), query.pageSize(), views);
    }

    private WorkflowInstanceDO findByEngineId(Long engineInstanceId) {
        String tenantId = requireTenant();
        return instanceMapper.selectOne(
                new LambdaQueryWrapper<WorkflowInstanceDO>()
                        .eq(WorkflowInstanceDO::getTenantId, tenantId)
                        .eq(WorkflowInstanceDO::getEngineInstanceId, engineInstanceId));
    }

    private Instant toInstant(java.util.Date date) {
        if (date == null) {
            return null;
        }
        return date.toInstant();
    }

    private String requireTenant() {
        String tenantId = tenantContext.currentTenantId();
        if (tenantId == null || tenantId.isBlank()) {
            throw WorkflowException.tenantMissing();
        }
        return tenantId;
    }
}
