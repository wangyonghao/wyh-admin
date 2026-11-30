package top.wyhao.cmn.workflow.api.event;

import top.wyhao.cmn.workflow.api.WorkflowInstanceStatus;

/**
 * 事务提交后发布的工作流事件；首版不持久化，宕机可能丢失。
 */
public record WorkflowEvent(
        String businessType,
        String businessId,
        Long instanceId,
        WorkflowInstanceStatus status,
        String action) {}
