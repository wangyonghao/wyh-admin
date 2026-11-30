package top.wyhao.cmn.workflow.persistence;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

@Mapper
public interface WorkflowBindingMapper extends BaseMapper<WorkflowBindingDO> {

    @Select(
            """
            SELECT pg_advisory_xact_lock(hashtext(#{tenantId} || ':' || #{flowCode}))
            """)
    void advisoryLock(@Param("tenantId") String tenantId, @Param("flowCode") String flowCode);

    @Select(
            """
            SELECT COUNT(1) FROM cmn_workflow_binding
            WHERE tenant_id = #{tenantId} AND flow_code = #{flowCode}
            """)
    long countByFlowCode(@Param("tenantId") String tenantId, @Param("flowCode") String flowCode);

    @Update(
            """
            UPDATE cmn_workflow_binding
            SET flow_code = #{flowCode}, updated_by = #{updatedBy}, updated_at = now()
            WHERE tenant_id = #{tenantId} AND business_type = #{businessType}
            """)
    int updateBinding(
            @Param("tenantId") String tenantId,
            @Param("businessType") String businessType,
            @Param("flowCode") String flowCode,
            @Param("updatedBy") String updatedBy);
}
