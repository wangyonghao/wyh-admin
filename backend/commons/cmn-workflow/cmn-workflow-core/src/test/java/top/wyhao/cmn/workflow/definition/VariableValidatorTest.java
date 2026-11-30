package top.wyhao.cmn.workflow.definition;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import top.wyhao.cmn.workflow.exception.WorkflowException;
import top.wyhao.cmn.workflow.spi.VariableDef;
import top.wyhao.cmn.workflow.spi.VariableType;

class VariableValidatorTest {

    @Test
    void injectsInitiatorAndRejectsCallerOverride() {
        List<VariableDef> defs =
                List.of(new VariableDef("amount", VariableType.NUMBER, true, "金额"));
        Map<String, Object> result =
                VariableValidator.validateAndNormalize(defs, Map.of("amount", 10), "u1");
        assertThat(result)
                .containsEntry("amount", 10)
                .containsEntry(VariableValidator.INITIATOR, "u1");

        assertThatThrownBy(
                        () ->
                                VariableValidator.validateAndNormalize(
                                        defs, Map.of("amount", 1, "initiator", "x"), "u1"))
                .isInstanceOf(WorkflowException.class)
                .extracting("code")
                .isEqualTo("WF_VARIABLE_INVALID");
    }

    @Test
    void rejectsMissingRequiredAndUnknownKeys() {
        List<VariableDef> defs =
                List.of(new VariableDef("flag", VariableType.BOOLEAN, true, null));
        assertThatThrownBy(() -> VariableValidator.validateAndNormalize(defs, Map.of(), "u1"))
                .isInstanceOf(WorkflowException.class);
        assertThatThrownBy(
                        () ->
                                VariableValidator.validateAndNormalize(
                                        defs, Map.of("flag", true, "extra", 1), "u1"))
                .isInstanceOf(WorkflowException.class);
    }
}
