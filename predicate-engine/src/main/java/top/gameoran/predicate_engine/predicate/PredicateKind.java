package top.gameoran.predicate_engine.predicate;

/**
 * Enumerates predicate kinds.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * PredicateKind kind = PredicateKind.COMPARISON;
 * }</pre>
 */
public enum PredicateKind {
    LOGIC,
    COMPARISON,
    EXISTS
}
