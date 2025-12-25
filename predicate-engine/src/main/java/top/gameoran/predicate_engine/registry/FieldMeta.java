package top.gameoran.predicate_engine.registry;

import top.gameoran.predicate_engine.mapping.ValueMapper;

/**
 * Field definition with name, column, and optional ValueMapper.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * FieldMeta meta = new FieldMeta("status", "t.status", mapper);
 * }</pre>
 */
public class FieldMeta {
    private final String name;
    private final String column;
    private final ValueMapper mapper;

    /**
     * Creates field metadata.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * FieldMeta meta = new FieldMeta("age", "t.age", null);
     * }</pre>
     *
     * @param name   field name
     * @param column column expression
     * @param mapper optional mapper
     */
    public FieldMeta(String name, String column, ValueMapper mapper) {
        this.name = name;
        this.column = column;
        this.mapper = mapper;
    }

    /**
     * Returns the field name.
     *
     * @return name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the column expression.
     *
     * @return column
     */
    public String getColumn() {
        return column;
    }

    /**
     * Returns the ValueMapper if configured.
     *
     * @return mapper or null
     */
    public ValueMapper getMapper() {
        return mapper;
    }
}
