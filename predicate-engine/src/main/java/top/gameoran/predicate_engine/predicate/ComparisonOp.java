package top.gameoran.predicate_engine.predicate;

/**
 * Comparison operators used by ComparisonPredicate.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * ComparisonOp op = ComparisonOp.EQ;
 * }</pre>
 */
public enum ComparisonOp {
    EQ,
    NE,
    GT,
    GE,
    LT,
    LE,
    IN,
    NOT_IN,
    LIKE,
    NOT_LIKE,
    IS_NULL,
    IS_NOT_NULL,
    BETWEEN,
    NOT_BETWEEN
}
