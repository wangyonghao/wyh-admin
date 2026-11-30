package top.wyhao.cmn.workflow.web.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import top.wyhao.cmn.workflow.api.WorkflowQueryService;
import top.wyhao.cmn.workflow.api.query.TaskQuery;
import top.wyhao.cmn.workflow.api.view.TaskView;
import top.wyhao.mybatis.query.PageResult;

@RestController
@RequestMapping("/api/workflow/tasks")
public class WorkflowQueryController {

    private final WorkflowQueryService queryService;

    public WorkflowQueryController(WorkflowQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping("/todo")
    public PageResult<TaskView> todo(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long pageSize,
            @RequestParam(required = false) String businessType,
            @RequestParam(required = false) String keyword) {
        return queryService.todo(new TaskQuery(page, pageSize, businessType, keyword));
    }

    @GetMapping("/done")
    public PageResult<TaskView> done(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long pageSize,
            @RequestParam(required = false) String businessType,
            @RequestParam(required = false) String keyword) {
        return queryService.done(new TaskQuery(page, pageSize, businessType, keyword));
    }
}
