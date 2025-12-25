package top.gameoran.predicate_engine.predicate;

import top.gameoran.predicate_engine.value.ValueExpr;

/**
 * Field comparison predicate with operator and value.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * Predicate p = new ComparisonPredicate("age", ComparisonOp.GT, ScalarValue.ofNumber(18));
 * }</pre>
 */
public class ComparisonPredicate implements Predicate {
    private final String field;
    private final ComparisonOp op;
    private final ValueExpr value;

    /**
     * Creates a comparison predicate.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * Predicate p = new ComparisonPredicate("age", ComparisonOp.GT, ScalarValue.ofNumber(18));
     * }</pre>
     *
     * @param field field name
     * @param op    comparison op
     * @param value value expression
     */
    public ComparisonPredicate(String field, ComparisonOp op, ValueExpr value) {
        this.field = field;
        this.op = op;
        this.value = value;
    }

    /**
     * Returns field name.
     *
     * @return field name
     */
    public String getField() {
        return field;
    }

    /**
     * Returns comparison operator.
     *
     * @return op
     */
    public ComparisonOp getOp() {
        return op;
    }

    /**
     * Returns value expression.
     *
     * @return value expression
     */
    public ValueExpr getValue() {
        return value;
    }

    /**
     * Returns predicate kind COMPARISON.
     *
     * @return predicate kind
     */
    public PredicateKind kind() {
        return PredicateKind.COMPARISON;
    }
}
