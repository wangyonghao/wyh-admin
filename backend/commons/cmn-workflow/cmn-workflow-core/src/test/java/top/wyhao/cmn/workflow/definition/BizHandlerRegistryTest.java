package top.wyhao.cmn.workflow.definition;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

import top.wyhao.cmn.workflow.exception.WorkflowException;
import top.wyhao.cmn.workflow.spi.VariableDef;
import top.wyhao.cmn.workflow.spi.WorkflowBizHandler;

class BizHandlerRegistryTest {

    @Test
    void rejectsDuplicateBusinessType() {
        WorkflowBizHandler a = handler("leave");
        WorkflowBizHandler b = handler("leave");
        assertThatThrownBy(() -> new BizHandlerRegistry(List.of(a, b)))
                .isInstanceOf(WorkflowException.class)
                .extracting("code")
                .isEqualTo("WF_DUPLICATE_BUSINESS_TYPE");
    }

    private static WorkflowBizHandler handler(String type) {
        return new WorkflowBizHandler() {
            @Override
            public String businessType() {
                return type;
            }

            @Override
            public String displayName() {
                return type;
            }

            @Override
            public List<VariableDef> variables() {
                return List.of();
            }
        };
    }
}
