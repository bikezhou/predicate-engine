package top.gameoran.predicate_engine.mapping;

import java.util.HashMap;
import java.util.Map;

public class DictValueMapper implements ValueMapper {
    private final Map<String, Object> dict;

    public DictValueMapper(Map<String, Object> dict) {
        this.dict = dict == null ? new HashMap<String, Object>() : new HashMap<String, Object>(dict);
    }

    public Object map(ValueMappingContext context) {
        Object rawValue = context.getRawValue();
        if (rawValue == null) {
            return null;
        }
        String key = String.valueOf(rawValue);
        if (dict.containsKey(key)) {
            return dict.get(key);
        }
        return rawValue;
    }
}
