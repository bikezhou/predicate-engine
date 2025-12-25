package top.gameoran.predicate_engine.value;

/**
 * Base class for value expressions used in predicates.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * ValueExpr value = ScalarValue.ofNumber(18);
 * }</pre>
 */
public abstract class ValueExpr {
    public abstract Object raw();

    public abstract ValueType type();
}
