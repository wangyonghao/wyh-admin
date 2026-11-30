package top.wyhao.cmn.workflow.api.view;

import java.time.Instant;

public record HistoryView(
        Long hisTaskId,
        String nodeCode,
        String nodeName,
        String handlerId,
        String skipType,
        String message,
        Instant completedAt) {}
