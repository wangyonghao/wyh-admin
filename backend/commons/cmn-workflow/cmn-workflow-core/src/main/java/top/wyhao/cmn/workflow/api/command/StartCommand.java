package top.wyhao.cmn.workflow.api.command;

import java.util.Map;

/**
 * @param businessId 最长 40（与引擎表字段对齐）
 */
public record StartCommand(
        String businessType, String businessId, String title, Map<String, Object> variables) {}
