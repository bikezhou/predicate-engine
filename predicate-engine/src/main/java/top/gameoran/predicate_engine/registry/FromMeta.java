package top.gameoran.predicate_engine.registry;

/**
 * Defines a whitelisted FROM clause by key.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * FromMeta orders = new FromMeta("orders", "orders o");
 * }</pre>
 */
public class FromMeta {
    private final String key;
    private final String from;

    /**
     * Creates a FROM mapping by key.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * FromMeta meta = new FromMeta("orders", "orders o");
     * }</pre>
     *
     * @param key  from key
     * @param from from clause
     */
    public FromMeta(String key, String from) {
        this.key = key;
        this.from = from;
    }

    /**
     * Returns the from key.
     *
     * @return key
     */
    public String getKey() {
        return key;
    }

    /**
     * Returns the FROM clause.
     *
     * @return from
     */
    public String getFrom() {
        return from;
    }
}
