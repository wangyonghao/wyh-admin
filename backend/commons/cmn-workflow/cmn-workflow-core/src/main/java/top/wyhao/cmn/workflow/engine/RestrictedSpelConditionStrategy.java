package top.wyhao.cmn.workflow.engine;

import java.util.Map;

import org.springframework.expression.EvaluationContext;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.SimpleEvaluationContext;

import top.wyhao.cmn.workflow.exception.WorkflowException;

/**
 * 受限 SpEL 条件求值：只读数据绑定，禁止类型引用、构造、Bean 与方法调用。
 */
public class RestrictedSpelConditionStrategy {

    public static final int MAX_EXPRESSION_LENGTH = 512;

    private final ExpressionParser parser = new SpelExpressionParser();

    public boolean evaluate(String expression, Map<String, Object> variables) {
        if (expression == null || expression.isBlank()) {
            throw WorkflowException.definitionInvalid("条件表达式为空");
        }
        if (expression.length() > MAX_EXPRESSION_LENGTH) {
            throw WorkflowException.definitionInvalid("条件表达式超过长度限制");
        }
        EvaluationContext context = SimpleEvaluationContext.forReadOnlyDataBinding().build();
        if (variables != null) {
            variables.forEach(context::setVariable);
        }
        Boolean result = parser.parseExpression(expression).getValue(context, Boolean.class);
        return Boolean.TRUE.equals(result);
    }

    /** 启动自检：恶意表达式必须被拒绝。 */
    public void selfCheck() {
        try {
            evaluate("T(java.lang.Runtime).getRuntime().exec('echo pwn')", Map.of());
            throw new IllegalStateException("受限 SpEL 未能拒绝类型引用");
        } catch (WorkflowException | org.springframework.expression.ParseException
                | org.springframework.expression.EvaluationException expected) {
            // expected
        }
        try {
            evaluate("new java.lang.String('x')", Map.of());
            throw new IllegalStateException("受限 SpEL 未能拒绝构造对象");
        } catch (WorkflowException | org.springframework.expression.ParseException
                | org.springframework.expression.EvaluationException expected) {
            // expected
        }
    }
}
