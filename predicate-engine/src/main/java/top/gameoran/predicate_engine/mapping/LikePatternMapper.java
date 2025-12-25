package top.gameoran.predicate_engine.mapping;

import top.gameoran.predicate_engine.predicate.ComparisonOp;

/**
 * Applies LIKE pattern wrapping when op is LIKE or NOT_LIKE.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * ValueMapper mapper = new LikePatternMapper(LikePatternMapper.Mode.CONTAINS);
 * Object mapped = mapper.map(new ValueMappingContext(field, ComparisonOp.LIKE, "abc"));
 * }</pre>
 */
public class LikePatternMapper implements ValueMapper {
    public enum Mode {
        CONTAINS,
        STARTS_WITH,
        ENDS_WITH,
        RAW
    }

    private final Mode mode;

    /**
     * Creates a LIKE pattern mapper with CONTAINS mode.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * ValueMapper mapper = new LikePatternMapper();
     * }</pre>
     */
    public LikePatternMapper() {
        this(Mode.CONTAINS);
    }

    /**
     * Creates a LIKE pattern mapper with a specific mode.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * ValueMapper mapper = new LikePatternMapper(LikePatternMapper.Mode.STARTS_WITH);
     * }</pre>
     *
     * @param mode like wrapping mode
     */
    public LikePatternMapper(Mode mode) {
        this.mode = mode == null ? Mode.CONTAINS : mode;
    }

    /**
     * Wraps values with '%' for LIKE/NOT_LIKE based on mode.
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
            String value = String.valueOf(rawValue);
            switch (mode) {
                case STARTS_WITH:
                    return value + "%";
                case ENDS_WITH:
                    return "%" + value;
                case RAW:
                    return value;
                case CONTAINS:
                default:
                    return "%" + value + "%";
            }
        }
        return rawValue;
    }
}
