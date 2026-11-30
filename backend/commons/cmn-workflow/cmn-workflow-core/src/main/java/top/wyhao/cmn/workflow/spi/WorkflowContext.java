package top.wyhao.cmn.workflow.spi;

import java.util.Map;

import top.wyhao.cmn.workflow.api.WorkflowInstanceStatus;

public record WorkflowContext(
        String businessType,
        String businessId,
        Long instanceId,
        Long engineInstanceId,
        String title,
        String initiatorId,
        WorkflowInstanceStatus status,
        Map<String, Object> variables,
        String comment) {}
