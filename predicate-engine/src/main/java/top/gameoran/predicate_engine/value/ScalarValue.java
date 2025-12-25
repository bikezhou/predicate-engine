package top.gameoran.predicate_engine.value;

/**
 * Scalar value expression with explicit ValueType.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * ScalarValue value = ScalarValue.ofString("abc");
 * }</pre>
 */
public class ScalarValue extends ValueExpr {
    private final Object value;
    private final ValueType valueType;

    /**
     * Creates a scalar value with explicit type.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * ScalarValue v = new ScalarValue(18, ValueType.NUMBER);
     * }</pre>
     *
     * @param value     raw value
     * @param valueType value type
     */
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

    /**
     * Returns raw scalar value.
     *
     * @return raw value
     */
    public Object raw() {
        return value;
    }

    /**
     * Returns scalar value type.
     *
     * @return value type
     */
    public ValueType type() {
        return valueType;
    }
}
