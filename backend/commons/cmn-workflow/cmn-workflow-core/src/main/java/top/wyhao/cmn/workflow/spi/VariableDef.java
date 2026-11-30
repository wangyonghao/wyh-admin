package top.wyhao.cmn.workflow.spi;

public record VariableDef(String name, VariableType type, boolean required, String description) {}
