package top.wyhao.cmn.workflow.spi;

import java.util.List;

import top.wyhao.mybatis.query.PageResult;

public interface WorkflowOrgProvider {

    List<String> handlerTypes();

    PageResult<HandlerOption> search(HandlerQuery query);
}
