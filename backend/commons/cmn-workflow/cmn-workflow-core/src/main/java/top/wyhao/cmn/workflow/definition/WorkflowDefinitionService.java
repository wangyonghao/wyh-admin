package top.wyhao.cmn.workflow.definition;

import java.time.Instant;

import org.dromara.warm.flow.core.FlowEngine;
import org.dromara.warm.flow.core.entity.Definition;
import org.springframework.transaction.annotation.Transactional;

import top.wyhao.cmn.workflow.exception.WorkflowException;
import top.wyhao.cmn.workflow.persistence.WorkflowAuditDO;
import top.wyhao.cmn.workflow.persistence.WorkflowAuditMapper;
import top.wyhao.cmn.workflow.persistence.WorkflowBindingMapper;
import top.wyhao.cmn.workflow.spi.WorkflowPermission;
import top.wyhao.cmn.workflow.spi.WorkflowTenantContext;
import top.wyhao.cmn.workflow.spi.WorkflowUserContext;

import me.ahoo.cosid.provider.DefaultIdGeneratorProvider;

/**
 * 发布与绑定。设计器保存草稿后，发布统一走本服务。
 */
public class WorkflowDefinitionService {

    private final WorkflowUserContext userContext;
    private final WorkflowTenantContext tenantContext;
    private final WorkflowBindingMapper bindingMapper;
    private final WorkflowAuditMapper auditMapper;
    private final DefinitionPublishValidator publishValidator;

    public WorkflowDefinitionService(
            WorkflowUserContext userContext,
            WorkflowTenantContext tenantContext,
            WorkflowBindingMapper bindingMapper,
            WorkflowAuditMapper auditMapper,
            DefinitionPublishValidator publishValidator) {
        this.userContext = userContext;
        this.tenantContext = tenantContext;
        this.bindingMapper = bindingMapper;
        this.auditMapper = auditMapper;
        this.publishValidator = publishValidator;
    }

    @Transactional(rollbackFor = Exception.class)
    public void publish(Long definitionId) {
        requirePermission(WorkflowPermission.PUBLISH);
        String tenantId = requireTenant();
        Definition definition = FlowEngine.defService().getById(definitionId);
        if (definition == null) {
            throw WorkflowException.definitionInvalid("流程定义不存在: " + definitionId);
        }
        bindingMapper.advisoryLock(tenantId, definition.getFlowCode());
        String warnings = publishValidator.validate(definition);
        FlowEngine.defService().publish(definitionId);
        writeAudit(tenantId, "PUBLISH", String.valueOf(definitionId), warnings);
    }

    @Transactional(rollbackFor = Exception.class)
    public void bind(String businessType, String flowCode) {
        requirePermission(WorkflowPermission.BIND);
        String tenantId = requireTenant();
        bindingMapper.advisoryLock(tenantId, flowCode);
        // 已发布校验由调用方保证；此处做结构安全校验入口
        publishValidator.validatePublishedFlowCode(flowCode);
        var existing =
                bindingMapper.selectOne(
                        new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<
                                        top.wyhao.cmn.workflow.persistence.WorkflowBindingDO>()
                                .eq(
                                        top.wyhao.cmn.workflow.persistence.WorkflowBindingDO::getTenantId,
                                        tenantId)
                                .eq(
                                        top.wyhao.cmn.workflow.persistence.WorkflowBindingDO
                                                ::getBusinessType,
                                        businessType));
        String userId = userContext.currentUserId();
        if (existing == null) {
            var row = new top.wyhao.cmn.workflow.persistence.WorkflowBindingDO();
            row.setId(DefaultIdGeneratorProvider.INSTANCE.getShare().generate());
            row.setTenantId(tenantId);
            row.setBusinessType(businessType);
            row.setFlowCode(flowCode);
            row.setCreatedBy(userId);
            row.setCreatedAt(Instant.now());
            bindingMapper.insert(row);
        } else {
            bindingMapper.updateBinding(tenantId, businessType, flowCode, userId);
        }
        writeAudit(tenantId, "BIND", businessType + "->" + flowCode, null);
    }

    public void assertFlowNotInUse(String flowCode) {
        String tenantId = requireTenant();
        if (bindingMapper.countByFlowCode(tenantId, flowCode) > 0) {
            throw WorkflowException.flowInUse(flowCode);
        }
    }

    private void writeAudit(String tenantId, String action, String target, String content) {
        WorkflowAuditDO audit = new WorkflowAuditDO();
        audit.setId(DefaultIdGeneratorProvider.INSTANCE.getShare().generate());
        audit.setTenantId(tenantId);
        audit.setAction(action);
        audit.setTarget(target);
        audit.setContent(content);
        audit.setOperatorId(userContext.currentUserId());
        audit.setCreatedAt(Instant.now());
        auditMapper.insert(audit);
    }

    private void requirePermission(WorkflowPermission permission) {
        if (!userContext.hasPermission(permission)) {
            throw WorkflowException.forbidden();
        }
    }

    private String requireTenant() {
        String tenantId = tenantContext.currentTenantId();
        if (tenantId == null || tenantId.isBlank()) {
            throw WorkflowException.tenantMissing();
        }
        return tenantId;
    }
}
