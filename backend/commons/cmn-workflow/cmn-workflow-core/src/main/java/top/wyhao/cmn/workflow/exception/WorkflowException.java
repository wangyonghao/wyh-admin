package top.wyhao.cmn.workflow.exception;

import top.wyhao.cmn.core.exception.BizException;

public class WorkflowException extends BizException {

    public WorkflowException(String message) {
        super(message);
    }

    public WorkflowException(String code, String message) {
        super(code, message);
    }

    public static WorkflowException of(String code, String message) {
        return new WorkflowException(code, message);
    }

    public static WorkflowException tenantMissing() {
        return of("WF_TENANT_MISSING", "缺少租户");
    }

    public static WorkflowException notBound(String businessType) {
        return of("WF_NOT_BOUND", "业务类型未绑定流程: " + businessType);
    }

    public static WorkflowException duplicateInstance(String businessType, String businessId) {
        return of("WF_DUPLICATE_INSTANCE", "单据已有进行中实例: " + businessType + "/" + businessId);
    }

    public static WorkflowException taskChanged() {
        return of("WF_TASK_CHANGED", "任务已被处理");
    }

    public static WorkflowException forbidden() {
        return of("WF_FORBIDDEN", "无权操作");
    }

    public static WorkflowException variableInvalid(String detail) {
        return of("WF_VARIABLE_INVALID", detail);
    }

    public static WorkflowException definitionInvalid(String detail) {
        return of("WF_DEFINITION_INVALID", detail);
    }

    public static WorkflowException flowInUse(String flowCode) {
        return of("WF_FLOW_IN_USE", "流程已绑定，禁止停用或删除: " + flowCode);
    }

    public static WorkflowException instanceNotFound(String businessType, String businessId) {
        return of("WF_INSTANCE_NOT_FOUND", "流程实例不存在: " + businessType + "/" + businessId);
    }

    public static WorkflowException duplicateBusinessType(String businessType) {
        return of("WF_DUPLICATE_BUSINESS_TYPE", "业务类型重复: " + businessType);
    }

    public static WorkflowException businessIdTooLong() {
        return of("WF_BUSINESS_ID_TOO_LONG", "businessId 最长 40 个字符");
    }
}
