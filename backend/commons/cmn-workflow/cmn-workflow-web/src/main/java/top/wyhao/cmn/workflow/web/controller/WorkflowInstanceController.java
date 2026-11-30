package top.wyhao.cmn.workflow.web.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import top.wyhao.cmn.workflow.api.WorkflowQueryService;
import top.wyhao.cmn.workflow.api.WorkflowService;
import top.wyhao.cmn.workflow.api.command.InstanceCommand;
import top.wyhao.cmn.workflow.api.view.HistoryView;

@RestController
@RequestMapping("/api/workflow/instances")
public class WorkflowInstanceController {

    private final WorkflowService workflowService;
    private final WorkflowQueryService queryService;

    public WorkflowInstanceController(
            WorkflowService workflowService, WorkflowQueryService queryService) {
        this.workflowService = workflowService;
        this.queryService = queryService;
    }

    @GetMapping("/{type}/{bizId}/history")
    public List<HistoryView> history(@PathVariable("type") String type, @PathVariable String bizId) {
        return queryService.history(type, bizId);
    }

    @PostMapping("/{type}/{bizId}/revoke")
    public void revoke(
            @PathVariable("type") String type,
            @PathVariable String bizId,
            @RequestBody(required = false) CommentBody body) {
        workflowService.revoke(new InstanceCommand(type, bizId, body == null ? null : body.comment()));
    }

    @PostMapping("/{type}/{bizId}/take-back")
    public void takeBack(
            @PathVariable("type") String type,
            @PathVariable String bizId,
            @RequestBody(required = false) CommentBody body) {
        workflowService.takeBack(
                new InstanceCommand(type, bizId, body == null ? null : body.comment()));
    }

    @PostMapping("/{type}/{bizId}/terminate")
    public void terminate(
            @PathVariable("type") String type,
            @PathVariable String bizId,
            @RequestBody(required = false) CommentBody body) {
        workflowService.terminate(
                new InstanceCommand(type, bizId, body == null ? null : body.comment()));
    }

    public record CommentBody(String comment) {}
}
