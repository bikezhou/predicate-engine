package top.gameoran.predicate_engine.mapping;

import java.util.HashMap;
import java.util.Map;

/**
 * Maps string values via a dictionary lookup.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * Map<String, Object> dict = new HashMap<String, Object>();
 * dict.put("enabled", 1);
 * ValueMapper mapper = new DictValueMapper(dict);
 * }</pre>
 */
public class DictValueMapper implements ValueMapper {
    private final Map<String, Object> dict;

    /**
     * Creates a dictionary-based mapper.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * ValueMapper mapper = new DictValueMapper(dict);
     * }</pre>
     *
     * @param dict dictionary map
     */
    public DictValueMapper(Map<String, Object> dict) {
        this.dict = dict == null ? new HashMap<String, Object>() : new HashMap<String, Object>(dict);
    }

    /**
     * Maps a value using the dictionary when key exists.
     *
     * @param context mapping context
     * @return mapped value
     */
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
