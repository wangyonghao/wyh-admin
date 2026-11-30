package top.wyhao.cmn.workflow.persistence;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

@Mapper
public interface WorkflowAuditMapper extends BaseMapper<WorkflowAuditDO> {}
