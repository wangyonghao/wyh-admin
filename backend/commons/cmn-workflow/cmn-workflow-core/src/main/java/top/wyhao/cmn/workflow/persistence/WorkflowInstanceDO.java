package top.wyhao.cmn.workflow.persistence;

import java.time.Instant;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

@Data
@TableName("cmn_workflow_instance")
public class WorkflowInstanceDO {

    @TableId
    private Long id;
    private String tenantId;
    private String businessType;
    private String businessId;
    private Long engineInstanceId;
    private String title;
    private String initiatorId;
    private String status;
    private Instant createdAt;
    private Instant updatedAt;
}
