package top.gameoran.predicate_engine.mapping;

import top.gameoran.predicate_engine.predicate.ComparisonOp;

/**
 * Applies LIKE pattern wrapping when op is LIKE or NOT_LIKE.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * ValueMapper mapper = new LikePatternMapper();
 * Object mapped = mapper.map(new ValueMappingContext(field, ComparisonOp.LIKE, "abc"));
 * }</pre>
 */
public class LikePatternMapper implements ValueMapper {
    /**
     * Creates a LIKE pattern mapper.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * ValueMapper mapper = new LikePatternMapper();
     * }</pre>
     */
    public LikePatternMapper() {
    }

    /**
     * Wraps values with '%' for LIKE/NOT_LIKE.
     *
     * @param context mapping context
     * @return mapped value
     */
    public Object map(ValueMappingContext context) {
        Object rawValue = context.getRawValue();
        if (rawValue == null) {
            return null;
        }
        ComparisonOp op = context.getOp();
        if (op == ComparisonOp.LIKE || op == ComparisonOp.NOT_LIKE) {
            return "%" + rawValue + "%";
        }
        return rawValue;
    }
}
