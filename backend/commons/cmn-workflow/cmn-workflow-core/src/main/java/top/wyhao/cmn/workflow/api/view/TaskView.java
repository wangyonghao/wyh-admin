package top.wyhao.cmn.workflow.api.view;

import java.time.Instant;

public record TaskView(
        Long taskId,
        Long engineInstanceId,
        String businessType,
        String businessId,
        String title,
        String nodeCode,
        String nodeName,
        Instant createdAt) {}
