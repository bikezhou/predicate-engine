package top.gameoran.predicate_engine.registry;

/**
 * Registry that resolves fromKey to a FromMeta.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * FromMeta meta = fromRegistry.get("orders");
 * }</pre>
 */
public interface FromRegistry {
    FromMeta get(String fromKey);
}
