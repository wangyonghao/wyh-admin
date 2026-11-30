package top.wyhao.cmn.workflow.web.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import top.wyhao.cmn.workflow.api.WorkflowService;
import top.wyhao.cmn.workflow.api.command.AssignCommand;
import top.wyhao.cmn.workflow.api.command.TaskCommand;

@RestController
@RequestMapping("/api/workflow/tasks")
public class WorkflowTaskController {

    private final WorkflowService workflowService;

    public WorkflowTaskController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @PostMapping("/{taskId}/approve")
    public void approve(@PathVariable Long taskId, @RequestBody(required = false) TaskBody body) {
        workflowService.approve(toTask(taskId, body));
    }

    @PostMapping("/{taskId}/reject")
    public void reject(@PathVariable Long taskId, @RequestBody(required = false) TaskBody body) {
        workflowService.reject(toTask(taskId, body));
    }

    @PostMapping("/{taskId}/submit")
    public void submit(@PathVariable Long taskId, @RequestBody(required = false) TaskBody body) {
        workflowService.submit(toTask(taskId, body));
    }

    @PostMapping("/{taskId}/transfer")
    public void transfer(@PathVariable Long taskId, @RequestBody AssignBody body) {
        workflowService.transfer(new AssignCommand(taskId, body.targetUserId(), body.comment()));
    }

    @PostMapping("/{taskId}/delegate")
    public void delegate(@PathVariable Long taskId, @RequestBody AssignBody body) {
        workflowService.delegate(new AssignCommand(taskId, body.targetUserId(), body.comment()));
    }

    private static TaskCommand toTask(Long taskId, TaskBody body) {
        if (body == null) {
            return new TaskCommand(taskId, null, Map.of());
        }
        return new TaskCommand(taskId, body.comment(), body.variables());
    }

    public record TaskBody(String comment, Map<String, Object> variables) {}

    public record AssignBody(String targetUserId, String comment) {}
}
