package top.wyhao.cmn.workflow.api.view;

import top.wyhao.cmn.workflow.api.WorkflowInstanceStatus;

public record InstanceView(
        Long id,
        String businessType,
        String businessId,
        Long engineInstanceId,
        String title,
        String initiatorId,
        WorkflowInstanceStatus status) {}
