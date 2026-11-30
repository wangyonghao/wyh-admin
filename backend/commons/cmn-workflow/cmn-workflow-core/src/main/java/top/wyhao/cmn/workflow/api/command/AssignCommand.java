package top.wyhao.cmn.workflow.api.command;

public record AssignCommand(Long taskId, String targetUserId, String comment) {}
