package top.gameoran.predicate_engine.value;

public class ScalarValue extends ValueExpr {
    private final Object value;
    private final ValueType valueType;

    public ScalarValue(Object value, ValueType valueType) {
        this.value = value;
        this.valueType = valueType;
    }

    public static ScalarValue of(Object value, ValueType valueType) {
        return new ScalarValue(value, valueType);
    }

    public static ScalarValue ofString(String value) {
        return new ScalarValue(value, ValueType.STRING);
    }

    public static ScalarValue ofNumber(Number value) {
        return new ScalarValue(value, ValueType.NUMBER);
    }

    public static ScalarValue ofBoolean(Boolean value) {
        return new ScalarValue(value, ValueType.BOOLEAN);
    }

    public Object raw() {
        return value;
    }

    public ValueType type() {
        return valueType;
    }
}
