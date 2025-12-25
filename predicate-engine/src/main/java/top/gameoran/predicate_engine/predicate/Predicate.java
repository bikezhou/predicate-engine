package top.gameoran.predicate_engine.predicate;

/**
 * Base interface for predicate nodes.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * Predicate p = new ComparisonPredicate("age", ComparisonOp.GT, ScalarValue.ofNumber(18));
 * }</pre>
 */
public interface Predicate {
    PredicateKind kind();
}
