package top.wyhao.cmn.workflow.definition;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import top.wyhao.cmn.workflow.exception.WorkflowException;
import top.wyhao.cmn.workflow.spi.WorkflowBizHandler;

public class BizHandlerRegistry {

    private final Map<String, WorkflowBizHandler> byType = new LinkedHashMap<>();

    public BizHandlerRegistry(List<WorkflowBizHandler> handlers) {
        if (handlers != null) {
            for (WorkflowBizHandler handler : handlers) {
                String type = handler.businessType();
                if (byType.containsKey(type)) {
                    throw WorkflowException.duplicateBusinessType(type);
                }
                byType.put(type, handler);
            }
        }
    }

    public WorkflowBizHandler require(String businessType) {
        WorkflowBizHandler handler = byType.get(businessType);
        if (handler == null) {
            throw WorkflowException.notBound(businessType);
        }
        return handler;
    }

    public WorkflowBizHandler get(String businessType) {
        return byType.get(businessType);
    }

    public Collection<WorkflowBizHandler> all() {
        return byType.values();
    }
}
