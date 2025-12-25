package top.gameoran.predicate_engine.registry;

import java.util.HashMap;
import java.util.Map;

/**
 * Simple map-backed field registry for whitelisted fields.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * FieldRegistry registry = new WhiteListFieldRegistry(fields, refs);
 * }</pre>
 */
public class WhiteListFieldRegistry implements FieldRegistry {
    private final Map<String, FieldMeta> fields;
    private final Map<String, FieldMeta> refs;

    /**
     * Creates a whitelist registry for fields and refs.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * FieldRegistry r = new WhiteListFieldRegistry(fields, refs);
     * }</pre>
     *
     * @param fields allowed fields
     * @param refs   allowed refs
     */
    public WhiteListFieldRegistry(Map<String, FieldMeta> fields, Map<String, FieldMeta> refs) {
        this.fields = fields == null ? new HashMap<String, FieldMeta>() : new HashMap<String, FieldMeta>(fields);
        this.refs = refs == null ? new HashMap<String, FieldMeta>() : new HashMap<String, FieldMeta>(refs);
    }

    /**
     * Returns field metadata by name.
     *
     * @param fieldName field name
     * @return field metadata or null
     */
    public FieldMeta get(String fieldName) {
        return fields.get(fieldName);
    }

    /**
     * Returns ref metadata by name.
     *
     * @param fieldRefName ref name
     * @return ref metadata or null
     */
    public FieldMeta getRef(String fieldRefName) {
        return refs.get(fieldRefName);
    }
}
