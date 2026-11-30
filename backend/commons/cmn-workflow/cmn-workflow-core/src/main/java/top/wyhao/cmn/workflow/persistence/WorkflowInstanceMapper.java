package top.wyhao.cmn.workflow.persistence;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

@Mapper
public interface WorkflowInstanceMapper extends BaseMapper<WorkflowInstanceDO> {

    @Select(
            """
            SELECT id, tenant_id, business_type, business_id, engine_instance_id, title,
                   initiator_id, status, created_at, updated_at
            FROM cmn_workflow_instance
            WHERE tenant_id = #{tenantId}
              AND business_type = #{businessType}
              AND business_id = #{businessId}
              AND status IN ('RUNNING','REJECTED','REVOKED')
            FOR UPDATE
            """)
    WorkflowInstanceDO lockActive(
            @Param("tenantId") String tenantId,
            @Param("businessType") String businessType,
            @Param("businessId") String businessId);

    @Select(
            """
            SELECT id, tenant_id, business_type, business_id, engine_instance_id, title,
                   initiator_id, status, created_at, updated_at
            FROM cmn_workflow_instance
            WHERE tenant_id = #{tenantId}
              AND engine_instance_id = #{engineInstanceId}
            FOR UPDATE
            """)
    WorkflowInstanceDO lockByEngineId(
            @Param("tenantId") String tenantId, @Param("engineInstanceId") Long engineInstanceId);
}
