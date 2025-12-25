package top.gameoran.predicate_engine.value;

/**
 * Value expression referencing another field.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * FieldRefValue ref = new FieldRefValue("age_ref");
 * }</pre>
 */
public class FieldRefValue extends ValueExpr {
    private final String fieldRef;

    /**
     * Creates a field reference value.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * FieldRefValue ref = new FieldRefValue("age_ref");
     * }</pre>
     *
     * @param fieldRef reference key
     */
    public FieldRefValue(String fieldRef) {
        this.fieldRef = fieldRef;
    }

    /**
     * Returns the field reference key.
     *
     * @return reference key
     */
    public String getFieldRef() {
        return fieldRef;
    }

    /**
     * Returns raw reference key.
     *
     * @return reference key
     */
    public Object raw() {
        return fieldRef;
    }

    /**
     * Returns value type FIELD_REF.
     *
     * @return value type
     */
    public ValueType type() {
        return ValueType.FIELD_REF;
    }
}
