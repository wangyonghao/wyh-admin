package top.wyhao.cmn.workflow.api;

import java.util.List;

import top.wyhao.cmn.workflow.api.query.TaskQuery;
import top.wyhao.cmn.workflow.api.view.HistoryView;
import top.wyhao.cmn.workflow.api.view.TaskView;
import top.wyhao.mybatis.query.PageResult;

/**
 * 待办 / 已办 / 审批历史查询。
 */
public interface WorkflowQueryService {

    PageResult<TaskView> todo(TaskQuery query);

    PageResult<TaskView> done(TaskQuery query);

    List<HistoryView> history(String businessType, String businessId);
}
