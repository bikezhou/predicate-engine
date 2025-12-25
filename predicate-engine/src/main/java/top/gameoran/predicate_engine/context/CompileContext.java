package top.gameoran.predicate_engine.context;

/**
 * Carries compilation context such as the BindContext.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * CompileContext ctx = new CompileContext(new JdbcBindContext());
 * BindContext bind = ctx.getBindContext();
 * }</pre>
 */
public class CompileContext {
    private final BindContext bindContext;

    /**
     * Creates a context with the given BindContext.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * CompileContext ctx = new CompileContext(new JdbcBindContext());
     * }</pre>
     *
     * @param bindContext bind context
     */
    public CompileContext(BindContext bindContext) {
        this.bindContext = bindContext;
    }

    /**
     * Returns the BindContext for the current compilation.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * BindContext bind = ctx.getBindContext();
     * }</pre>
     *
     * @return bind context
     */
    public BindContext getBindContext() {
        return bindContext;
    }
}
