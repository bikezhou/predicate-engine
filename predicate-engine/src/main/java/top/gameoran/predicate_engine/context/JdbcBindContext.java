package top.gameoran.predicate_engine.context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * BindContext implementation that uses '?' placeholders.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * BindContext ctx = new JdbcBindContext();
 * String p1 = ctx.bindValue(100);
 * }</pre>
 */
public class JdbcBindContext implements BindContext {
    private final List<Object> params = new ArrayList<Object>();

    /**
     * Clears all bound parameters.
     */
    public void clear() {
        params.clear();
    }

    /**
     * Binds a value and returns '?'.
     *
     * @param value value to bind
     * @return placeholder
     */
    public String bindValue(Object value) {
        params.add(value);
        return "?";
    }

    /**
     * Returns bound params.
     *
     * @return params
     */
    public List<Object> getParams() {
        return Collections.unmodifiableList(params);
    }
}
