package top.wyhao.cmn.workflow.persistence;

import java.time.Instant;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

@Data
@TableName("cmn_workflow_audit")
public class WorkflowAuditDO {

    @TableId
    private Long id;
    private String tenantId;
    private String action;
    private String target;
    private String content;
    private String operatorId;
    private Instant createdAt;
}
