package top.gameoran.predicate_engine.value;

public class FieldRefValue extends ValueExpr {
    private final String fieldRef;

    public FieldRefValue(String fieldRef) {
        this.fieldRef = fieldRef;
    }

    public String getFieldRef() {
        return fieldRef;
    }

    public Object raw() {
        return fieldRef;
    }

    public ValueType type() {
        return ValueType.FIELD_REF;
    }
}
