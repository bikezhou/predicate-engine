package top.gameoran.predicate_engine.registry;

import java.util.HashMap;
import java.util.Map;

/**
 * Map-backed whitelist implementation for FROM clauses.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * FromRegistry fromRegistry = new WhiteListFromRegistry(fromMap);
 * }</pre>
 */
public class WhiteListFromRegistry implements FromRegistry {
    private final Map<String, FromMeta> fromMap;

    /**
     * Creates a whitelist registry for FROM clauses.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * FromRegistry r = new WhiteListFromRegistry(fromMap);
     * }</pre>
     *
     * @param fromMap allowed from entries
     */
    public WhiteListFromRegistry(Map<String, FromMeta> fromMap) {
        this.fromMap = fromMap == null ? new HashMap<String, FromMeta>() : new HashMap<String, FromMeta>(fromMap);
    }

    /**
     * Returns FromMeta by key.
     *
     * @param fromKey key
     * @return meta or null
     */
    public FromMeta get(String fromKey) {
        return fromMap.get(fromKey);
    }
}
