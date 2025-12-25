package top.gameoran.predicate_engine.context;

import java.util.List;

/**
 * Binds runtime values to placeholders and exposes the parameter list.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * BindContext ctx = new JdbcBindContext();
 * String p1 = ctx.bindValue(42);
 * List<Object> params = ctx.getParams();
 * }</pre>
 */
public interface BindContext {
    void clear();

    String bindValue(Object value);

    List<Object> getParams();
}
