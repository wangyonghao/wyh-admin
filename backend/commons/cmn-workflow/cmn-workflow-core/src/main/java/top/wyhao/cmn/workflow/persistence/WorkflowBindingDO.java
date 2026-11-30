package top.wyhao.cmn.workflow.persistence;

import java.time.Instant;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

@Data
@TableName("cmn_workflow_binding")
public class WorkflowBindingDO {

    @TableId
    private Long id;
    private String tenantId;
    private String businessType;
    private String flowCode;
    private String createdBy;
    private Instant createdAt;
    private String updatedBy;
    private Instant updatedAt;
}
