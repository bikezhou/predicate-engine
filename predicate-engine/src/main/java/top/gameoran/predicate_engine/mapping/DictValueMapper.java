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
 * ValueMapper mapper = new DictValueMapper(dict, true);
 * }</pre>
 * <p>
 * By default, this mapper is strict and throws when a key is missing.
 */
public class DictValueMapper implements ValueMapper {
    private final Map<String, Object> dict;
    private final boolean strict;

    /**
     * Creates a dictionary-based mapper in strict mode.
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
        this(dict, true);
    }

    /**
     * Creates a dictionary-based mapper with strict mode.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * ValueMapper mapper = new DictValueMapper(dict, true);
     * }</pre>
     *
     * @param dict dictionary map
     * @param strict when true, throws if key is missing
     */
    public DictValueMapper(Map<String, Object> dict, boolean strict) {
        this.dict = dict == null ? new HashMap<String, Object>() : new HashMap<String, Object>(dict);
        this.strict = strict;
    }

    /**
     * Maps a value using the dictionary when key exists.
     * <p>
     * In strict mode, throws when the key is missing.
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
        if (strict) {
            throw new IllegalArgumentException("Unknown dict key: " + key);
        }
        return rawValue;
    }
}
