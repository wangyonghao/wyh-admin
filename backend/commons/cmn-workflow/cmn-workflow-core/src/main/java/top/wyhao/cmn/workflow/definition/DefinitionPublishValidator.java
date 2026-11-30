package top.wyhao.cmn.workflow.definition;

import java.util.ArrayList;
import java.util.List;

import org.dromara.warm.flow.core.FlowEngine;
import org.dromara.warm.flow.core.entity.Definition;
import org.dromara.warm.flow.core.entity.Node;
import org.dromara.warm.flow.core.enums.NodeType;

import top.wyhao.cmn.workflow.exception.WorkflowException;

/**
 * 发布前结构与安全校验。首版校验开始→发起人节点；SpEL 恶意入口拒绝。
 */
public class DefinitionPublishValidator {

    public String validate(Definition definition) {
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        List<Node> nodes = FlowEngine.nodeService().getByDefId(definition.getId());
        if (nodes == null || nodes.isEmpty()) {
            errors.add("流程无节点");
        } else {
            Node start =
                    nodes.stream()
                            .filter(n -> NodeType.isStart(n.getNodeType()))
                            .findFirst()
                            .orElse(null);
            if (start == null) {
                errors.add("缺少开始节点");
            }
            // 发起人节点办理人应为 ${initiator}——完整跳转图校验在后续迭代中补齐
            boolean hasInitiator =
                    nodes.stream()
                            .anyMatch(
                                    n ->
                                            n.getPermissionFlag() != null
                                                    && n.getPermissionFlag().contains("${initiator}"));
            if (!hasInitiator) {
                errors.add("须存在办理人为 ${initiator} 的发起人节点");
            }
            for (Node node : nodes) {
                if (containsForbiddenSpel(node.getPermissionFlag())) {
                    errors.add("办理人表达式禁止使用危险 SpEL: " + node.getNodeCode());
                }
                if (node.getListenerType() != null && !node.getListenerType().isBlank()) {
                    errors.add("禁止配置在线监听器: " + node.getNodeCode());
                }
            }
        }
        if (definition.getListenerType() != null && !definition.getListenerType().isBlank()) {
            errors.add("禁止在流程定义上配置监听器");
        }
        if (!errors.isEmpty()) {
            throw WorkflowException.definitionInvalid(String.join("; ", errors));
        }
        return warnings.isEmpty() ? null : String.join("; ", warnings);
    }

    public void validatePublishedFlowCode(String flowCode) {
        Definition published = FlowEngine.defService().getPublishByFlowCode(flowCode);
        if (published == null) {
            throw WorkflowException.definitionInvalid("不存在已发布流程: " + flowCode);
        }
        validate(published);
    }

    private boolean containsForbiddenSpel(String text) {
        if (text == null || text.isBlank()) {
            return false;
        }
        String t = text.trim();
        return t.contains("T(") || t.contains("new ") || t.contains("@");
    }
}
