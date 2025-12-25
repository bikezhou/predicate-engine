package top.gameoran.predicate_engine.value;

/**
 * Enumerates supported value types.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * ValueType type = ValueType.STRING;
 * }</pre>
 */
public enum ValueType {
    NULL,
    STRING,
    NUMBER,
    BOOLEAN,
    LIST,
    FIELD_REF
}
