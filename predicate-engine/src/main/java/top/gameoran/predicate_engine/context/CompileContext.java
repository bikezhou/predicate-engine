package top.gameoran.predicate_engine.context;

public class CompileContext {
    private final BindContext bindContext;

    public CompileContext(BindContext bindContext) {
        this.bindContext = bindContext;
    }

    public BindContext getBindContext() {
        return bindContext;
    }
}
