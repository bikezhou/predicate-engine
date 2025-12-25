package top.gameoran.predicate_engine.compiler;

import top.gameoran.predicate_engine.context.BindContext;
import top.gameoran.predicate_engine.registry.FieldRegistry;

public abstract class AbstractCompiler<R> implements Compiler<R> {
    protected final BindContext bindContext;
    protected final FieldRegistry fieldRegistry;

    protected AbstractCompiler(BindContext bindContext, FieldRegistry fieldRegistry) {
        this.bindContext = bindContext;
        this.fieldRegistry = fieldRegistry;
    }
}
