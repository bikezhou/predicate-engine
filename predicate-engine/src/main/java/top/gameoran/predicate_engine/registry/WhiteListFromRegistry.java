package top.gameoran.predicate_engine.registry;

import java.util.HashMap;
import java.util.Map;

public class WhiteListFromRegistry implements FromRegistry {
    private final Map<String, FromMeta> fromMap;

    public WhiteListFromRegistry(Map<String, FromMeta> fromMap) {
        this.fromMap = fromMap == null ? new HashMap<String, FromMeta>() : new HashMap<String, FromMeta>(fromMap);
    }

    public FromMeta get(String fromKey) {
        return fromMap.get(fromKey);
    }
}
