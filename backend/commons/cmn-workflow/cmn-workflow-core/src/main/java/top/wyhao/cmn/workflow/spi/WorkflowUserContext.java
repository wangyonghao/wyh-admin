package top.wyhao.cmn.workflow.spi;

import java.util.List;

public interface WorkflowUserContext {

    String currentUserId();

    List<String> currentPermissions();

    boolean hasPermission(WorkflowPermission permission);
}
