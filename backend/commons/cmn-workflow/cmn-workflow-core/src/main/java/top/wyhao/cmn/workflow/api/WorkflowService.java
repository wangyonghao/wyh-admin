package top.wyhao.cmn.workflow.api;

import top.wyhao.cmn.workflow.api.command.AssignCommand;
import top.wyhao.cmn.workflow.api.command.InstanceCommand;
import top.wyhao.cmn.workflow.api.command.StartCommand;
import top.wyhao.cmn.workflow.api.command.TaskCommand;
import top.wyhao.cmn.workflow.api.view.InstanceView;

/**
 * 审批操作门面。操作人与租户一律取自上下文，不接受调用方传入。
 */
public interface WorkflowService {

    InstanceView start(StartCommand cmd);

    void submit(TaskCommand cmd);

    void approve(TaskCommand cmd);

    void reject(TaskCommand cmd);

    void terminate(InstanceCommand cmd);

    void revoke(InstanceCommand cmd);

    void takeBack(InstanceCommand cmd);

    void transfer(AssignCommand cmd);

    void delegate(AssignCommand cmd);
}
