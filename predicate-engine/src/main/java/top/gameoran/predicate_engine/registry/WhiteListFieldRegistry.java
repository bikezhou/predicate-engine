package top.gameoran.predicate_engine.registry;

import java.util.HashMap;
import java.util.Map;

public class WhiteListFieldRegistry implements FieldRegistry {
    private final Map<String, FieldMeta> fields;
    private final Map<String, FieldMeta> refs;

    public WhiteListFieldRegistry(Map<String, FieldMeta> fields, Map<String, FieldMeta> refs) {
        this.fields = fields == null ? new HashMap<String, FieldMeta>() : new HashMap<String, FieldMeta>(fields);
        this.refs = refs == null ? new HashMap<String, FieldMeta>() : new HashMap<String, FieldMeta>(refs);
    }

    public FieldMeta get(String fieldName) {
        return fields.get(fieldName);
    }

    public FieldMeta getRef(String fieldRefName) {
        return refs.get(fieldRefName);
    }
}
