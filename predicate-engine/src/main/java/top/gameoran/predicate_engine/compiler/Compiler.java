package top.gameoran.predicate_engine.compiler;

import top.gameoran.predicate_engine.predicate.Predicate;

/**
 * Compiles a Predicate into a target representation.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * Compiler<CompiledQuery> compiler = new QuerySqlCompiler(ctx, registry);
 * CompiledQuery query = compiler.compile(predicate);
 * }</pre>
 */
public interface Compiler<R> {
    R compile(Predicate predicate);
}
