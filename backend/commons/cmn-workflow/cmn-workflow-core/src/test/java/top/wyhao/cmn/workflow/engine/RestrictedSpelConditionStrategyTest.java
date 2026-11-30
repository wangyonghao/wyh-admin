package top.wyhao.cmn.workflow.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;

import org.junit.jupiter.api.Test;

class RestrictedSpelConditionStrategyTest {

    private final RestrictedSpelConditionStrategy strategy = new RestrictedSpelConditionStrategy();

    @Test
    void evaluatesSimpleVariableExpression() {
        assertThat(strategy.evaluate("#amount > 10", Map.of("amount", 20))).isTrue();
        assertThat(strategy.evaluate("#amount > 10", Map.of("amount", 5))).isFalse();
    }

    @Test
    void selfCheckRejectsMaliciousExpressions() {
        assertThatCode(strategy::selfCheck).doesNotThrowAnyException();
    }

    @Test
    void rejectsOversizedExpression() {
        String expr = "#a".repeat(300);
        assertThatThrownBy(() -> strategy.evaluate(expr, Map.of()))
                .hasMessageContaining("长度");
    }
}
