package top.wyhao.cmn.workflow.engine;

import java.util.List;

import org.dromara.warm.flow.core.handler.PermissionHandler;

import top.wyhao.cmn.workflow.spi.WorkflowUserContext;

/**
 * Warm-Flow PermissionHandler，委托 {@link WorkflowUserContext}。
 */
public class WorkflowPermissionHandler implements PermissionHandler {

    private final WorkflowUserContext userContext;

    public WorkflowPermissionHandler(WorkflowUserContext userContext) {
        this.userContext = userContext;
    }

    @Override
    public List<String> permissions() {
        return userContext.currentPermissions();
    }

    @Override
    public String getHandler() {
        return userContext.currentUserId();
    }
}
