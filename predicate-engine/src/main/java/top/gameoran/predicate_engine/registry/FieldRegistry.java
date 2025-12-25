package top.gameoran.predicate_engine.registry;

public interface FieldRegistry {
    FieldMeta get(String fieldName);

    FieldMeta getRef(String fieldRefName);
}
