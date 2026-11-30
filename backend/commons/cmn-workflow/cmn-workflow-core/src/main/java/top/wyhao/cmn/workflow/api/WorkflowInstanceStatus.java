package top.wyhao.cmn.workflow.api;

public enum WorkflowInstanceStatus {
    RUNNING,
    REJECTED,
    REVOKED,
    APPROVED,
    TERMINATED;

    public boolean active() {
        return this == RUNNING || this == REJECTED || this == REVOKED;
    }
}
