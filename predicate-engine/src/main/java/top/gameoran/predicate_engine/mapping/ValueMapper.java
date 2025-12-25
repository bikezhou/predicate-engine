package top.gameoran.predicate_engine.mapping;

/**
 * Maps raw values based on field and operator context.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * Object mapped = mapper.map(new ValueMappingContext(field, op, raw));
 * }</pre>
 */
public interface ValueMapper {
    Object map(ValueMappingContext context);
}
