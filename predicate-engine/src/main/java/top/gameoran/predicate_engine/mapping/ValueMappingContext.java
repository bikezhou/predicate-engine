package top.gameoran.predicate_engine.mapping;

import top.gameoran.predicate_engine.predicate.ComparisonOp;
import top.gameoran.predicate_engine.registry.FieldMeta;

public class ValueMappingContext {
    private final FieldMeta field;
    private final ComparisonOp op;
    private final Object rawValue;

    public ValueMappingContext(FieldMeta field, ComparisonOp op, Object rawValue) {
        this.field = field;
        this.op = op;
        this.rawValue = rawValue;
    }

    public FieldMeta getField() {
        return field;
    }

    public ComparisonOp getOp() {
        return op;
    }

    public Object getRawValue() {
        return rawValue;
    }
}
