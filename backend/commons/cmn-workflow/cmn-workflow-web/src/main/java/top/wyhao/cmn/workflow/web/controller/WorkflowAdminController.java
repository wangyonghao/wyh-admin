package top.wyhao.cmn.workflow.web.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import top.wyhao.cmn.workflow.definition.BizHandlerRegistry;
import top.wyhao.cmn.workflow.definition.WorkflowDefinitionService;

@RestController
@RequestMapping("/api/workflow")
public class WorkflowAdminController {

    private final BizHandlerRegistry bizHandlerRegistry;
    private final WorkflowDefinitionService definitionService;

    public WorkflowAdminController(
            BizHandlerRegistry bizHandlerRegistry, WorkflowDefinitionService definitionService) {
        this.bizHandlerRegistry = bizHandlerRegistry;
        this.definitionService = definitionService;
    }

    @GetMapping("/business-types")
    public List<BusinessTypeView> businessTypes() {
        return bizHandlerRegistry.all().stream()
                .map(h -> new BusinessTypeView(h.businessType(), h.displayName()))
                .toList();
    }

    @PutMapping("/bindings/{type}")
    public void bind(@PathVariable("type") String type, @RequestBody BindBody body) {
        definitionService.bind(type, body.flowCode());
    }

    @PostMapping("/definitions/{id}/publish")
    public void publish(@PathVariable Long id) {
        definitionService.publish(id);
    }

    public record BusinessTypeView(String businessType, String displayName) {}

    public record BindBody(String flowCode) {}
}
