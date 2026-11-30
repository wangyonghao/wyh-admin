package top.wyhao.cmn.workflow.spi;

import java.util.function.Supplier;

public interface WorkflowTenantContext {

    String currentTenantId();

    <T> T runAs(String tenantId, Supplier<T> action);
}
