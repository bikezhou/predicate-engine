package top.gameoran.predicate_engine.mapping;

import top.gameoran.predicate_engine.predicate.ComparisonOp;
import top.gameoran.predicate_engine.registry.FieldMeta;

/**
 * Context for ValueMapper with field, operator, and raw value.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * ValueMappingContext ctx = new ValueMappingContext(field, op, raw);
 * }</pre>
 */
public class ValueMappingContext {
    private final FieldMeta field;
    private final ComparisonOp op;
    private final Object rawValue;

    /**
     * Creates mapping context.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * ValueMappingContext ctx = new ValueMappingContext(field, op, raw);
     * }</pre>
     *
     * @param field    field metadata
     * @param op       comparison op
     * @param rawValue raw value
     */
    public ValueMappingContext(FieldMeta field, ComparisonOp op, Object rawValue) {
        this.field = field;
        this.op = op;
        this.rawValue = rawValue;
    }

    /**
     * Returns the field metadata.
     *
     * @return field meta
     */
    public FieldMeta getField() {
        return field;
    }

    /**
     * Returns the comparison operator.
     *
     * @return op
     */
    public ComparisonOp getOp() {
        return op;
    }

    /**
     * Returns the raw value.
     *
     * @return raw value
     */
    public Object getRawValue() {
        return rawValue;
    }
}
