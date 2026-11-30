package top.wyhao.cmn.workflow.definition;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import top.wyhao.cmn.workflow.exception.WorkflowException;
import top.wyhao.cmn.workflow.spi.VariableDef;
import top.wyhao.cmn.workflow.spi.VariableType;

/**
 * 发起 / 提交 / 审批时校验业务变量类型与必填项。{@code initiator} 为保留变量。
 */
public final class VariableValidator {

    public static final String INITIATOR = "initiator";

    private VariableValidator() {}

    public static Map<String, Object> validateAndNormalize(
            List<VariableDef> defs, Map<String, Object> raw, String initiatorId) {
        Map<String, Object> input = raw == null ? Map.of() : raw;
        if (input.containsKey(INITIATOR)) {
            throw WorkflowException.variableInvalid("initiator 为保留变量，禁止由调用方传入");
        }
        Map<String, VariableDef> defMap = new HashMap<>();
        if (defs != null) {
            for (VariableDef def : defs) {
                defMap.put(def.name(), def);
            }
        }
        Map<String, Object> result = new HashMap<>();
        for (VariableDef def : defMap.values()) {
            Object value = input.get(def.name());
            if (value == null) {
                if (def.required()) {
                    throw WorkflowException.variableInvalid("缺少必填变量: " + def.name());
                }
                continue;
            }
            result.put(def.name(), coerce(def, value));
        }
        for (String key : input.keySet()) {
            if (!defMap.containsKey(key)) {
                throw WorkflowException.variableInvalid("未声明的变量: " + key);
            }
        }
        result.put(INITIATOR, initiatorId);
        return result;
    }

    private static Object coerce(VariableDef def, Object value) {
        return switch (def.type()) {
            case STRING -> {
                if (!(value instanceof String) && !(value instanceof Number) && !(value instanceof Boolean)) {
                    throw typeError(def);
                }
                yield String.valueOf(value);
            }
            case NUMBER -> {
                if (value instanceof Number number) {
                    yield number;
                }
                if (value instanceof String text) {
                    try {
                        yield Double.parseDouble(text);
                    } catch (NumberFormatException ex) {
                        throw typeError(def);
                    }
                }
                throw typeError(def);
            }
            case BOOLEAN -> {
                if (value instanceof Boolean bool) {
                    yield bool;
                }
                if (value instanceof String text) {
                    if ("true".equalsIgnoreCase(text) || "false".equalsIgnoreCase(text)) {
                        yield Boolean.parseBoolean(text);
                    }
                }
                throw typeError(def);
            }
            case LIST -> {
                if (value instanceof Collection<?> collection) {
                    yield List.copyOf(collection);
                }
                throw typeError(def);
            }
        };
    }

    private static WorkflowException typeError(VariableDef def) {
        return WorkflowException.variableInvalid(
                "变量类型错误: " + def.name() + " 期望 " + def.type());
    }
}
