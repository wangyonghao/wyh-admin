package top.wyhao.cmn.workflow.autoconfigure;

import java.util.List;

import org.dromara.warm.flow.core.handler.PermissionHandler;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.util.Assert;

import top.wyhao.tenant.config.TenantTableRegistry;

import top.wyhao.cmn.workflow.api.WorkflowQueryService;
import top.wyhao.cmn.workflow.api.WorkflowService;
import top.wyhao.cmn.workflow.definition.BizHandlerRegistry;
import top.wyhao.cmn.workflow.definition.DefinitionPublishValidator;
import top.wyhao.cmn.workflow.definition.WorkflowDefinitionService;
import top.wyhao.cmn.workflow.engine.RestrictedSpelConditionStrategy;
import top.wyhao.cmn.workflow.engine.WorkflowPermissionHandler;
import top.wyhao.cmn.workflow.persistence.WorkflowAuditMapper;
import top.wyhao.cmn.workflow.persistence.WorkflowBindingMapper;
import top.wyhao.cmn.workflow.persistence.WorkflowInstanceMapper;
import top.wyhao.cmn.workflow.service.WorkflowQueryServiceImpl;
import top.wyhao.cmn.workflow.service.WorkflowServiceImpl;
import top.wyhao.cmn.workflow.spi.WorkflowBizHandler;
import top.wyhao.cmn.workflow.spi.WorkflowOrgProvider;
import top.wyhao.cmn.workflow.spi.WorkflowTenantContext;
import top.wyhao.cmn.workflow.spi.WorkflowUserContext;

@AutoConfiguration
@MapperScan("top.wyhao.cmn.workflow.persistence")
public class WorkflowAutoConfiguration {

    public WorkflowAutoConfiguration(
            WorkflowUserContext userContext,
            WorkflowTenantContext tenantContext,
            WorkflowOrgProvider orgProvider,
            ObjectProvider<TenantTableRegistry> tenantTableRegistry) {
        Assert.notNull(userContext, "WorkflowUserContext 必须由宿主提供");
        Assert.notNull(tenantContext, "WorkflowTenantContext 必须由宿主提供");
        Assert.notNull(orgProvider, "WorkflowOrgProvider 必须由宿主提供");
        TenantTableRegistry registry = tenantTableRegistry.getIfAvailable();
        if (registry != null) {
            for (String table :
                    new String[] {
                        "flow_definition",
                        "flow_node",
                        "flow_skip",
                        "flow_instance",
                        "flow_task",
                        "flow_his_task",
                        "flow_user",
                        "cmn_workflow_binding",
                        "cmn_workflow_instance",
                        "cmn_workflow_audit"
                    }) {
                registry.register(table);
            }
        }
    }

    @Bean
    public RestrictedSpelConditionStrategy restrictedSpelConditionStrategy() {
        RestrictedSpelConditionStrategy strategy = new RestrictedSpelConditionStrategy();
        strategy.selfCheck();
        return strategy;
    }

    @Bean
    public BizHandlerRegistry bizHandlerRegistry(List<WorkflowBizHandler> handlers) {
        return new BizHandlerRegistry(handlers);
    }

    @Bean
    @ConditionalOnMissingBean
    public PermissionHandler workflowPermissionHandler(WorkflowUserContext userContext) {
        return new WorkflowPermissionHandler(userContext);
    }

    @Bean
    public DefinitionPublishValidator definitionPublishValidator() {
        return new DefinitionPublishValidator();
    }

    @Bean
    public WorkflowDefinitionService workflowDefinitionService(
            WorkflowUserContext userContext,
            WorkflowTenantContext tenantContext,
            WorkflowBindingMapper bindingMapper,
            WorkflowAuditMapper auditMapper,
            DefinitionPublishValidator publishValidator) {
        return new WorkflowDefinitionService(
                userContext, tenantContext, bindingMapper, auditMapper, publishValidator);
    }

    @Bean
    public WorkflowService workflowService(
            WorkflowUserContext userContext,
            WorkflowTenantContext tenantContext,
            WorkflowBindingMapper bindingMapper,
            WorkflowInstanceMapper instanceMapper,
            BizHandlerRegistry bizHandlerRegistry,
            ApplicationEventPublisher eventPublisher) {
        return new WorkflowServiceImpl(
                userContext,
                tenantContext,
                bindingMapper,
                instanceMapper,
                bizHandlerRegistry,
                eventPublisher);
    }

    @Bean
    public WorkflowQueryService workflowQueryService(
            WorkflowUserContext userContext,
            WorkflowTenantContext tenantContext,
            WorkflowInstanceMapper instanceMapper) {
        return new WorkflowQueryServiceImpl(userContext, tenantContext, instanceMapper);
    }
}
