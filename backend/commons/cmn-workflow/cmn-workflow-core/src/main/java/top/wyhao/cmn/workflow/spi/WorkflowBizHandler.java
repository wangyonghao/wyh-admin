package top.wyhao.cmn.workflow.spi;

import java.util.List;

public interface WorkflowBizHandler {

    String businessType();

    String displayName();

    List<VariableDef> variables();

    default void onSubmitted(WorkflowContext ctx) {}

    default void onApproved(WorkflowContext ctx) {}

    default void onRejected(WorkflowContext ctx) {}

    default void onRevoked(WorkflowContext ctx) {}

    default void onTerminated(WorkflowContext ctx) {}
}
