package top.gameoran.predicate_engine.compiler;

import top.gameoran.predicate_engine.context.CompileContext;
import top.gameoran.predicate_engine.registry.FieldRegistry;

/**
 * Base compiler implementation holding common dependencies.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, registry);
 * }</pre>
 */
public abstract class AbstractCompiler<R> implements Compiler<R> {
    protected final CompileContext context;
    protected final FieldRegistry fieldRegistry;

    /**
     * Creates a compiler with required dependencies.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * QuerySqlCompiler c = new QuerySqlCompiler(ctx, registry);
     * }</pre>
     *
     * @param context       compile context
     * @param fieldRegistry field registry
     */
    protected AbstractCompiler(CompileContext context, FieldRegistry fieldRegistry) {
        this.context = context;
        this.fieldRegistry = fieldRegistry;
    }
}
