package top.gameoran.predicate_engine.registry;

/**
 * Registry for field metadata and field reference metadata.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * FieldMeta meta = registry.get("age");
 * FieldMeta ref = registry.getRef("age_ref");
 * }</pre>
 */
public interface FieldRegistry {
    FieldMeta get(String fieldName);

    FieldMeta getRef(String fieldRefName);
}
