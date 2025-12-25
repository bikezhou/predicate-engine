package top.gameoran.predicate_engine.registry;

import top.gameoran.predicate_engine.mapping.ValueMapper;

public class FieldMeta {
    private final String name;
    private final String column;
    private final ValueMapper mapper;

    public FieldMeta(String name, String column, ValueMapper mapper) {
        this.name = name;
        this.column = column;
        this.mapper = mapper;
    }

    public String getName() {
        return name;
    }

    public String getColumn() {
        return column;
    }

    public ValueMapper getMapper() {
        return mapper;
    }
}
