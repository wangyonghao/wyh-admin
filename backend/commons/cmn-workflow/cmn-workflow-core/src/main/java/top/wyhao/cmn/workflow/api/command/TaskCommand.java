package top.wyhao.cmn.workflow.api.command;

import java.util.Map;

public record TaskCommand(Long taskId, String comment, Map<String, Object> variables) {}
