package top.gameoran.predicate_engine.context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * BindContext implementation using MyBatis-style placeholders.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * BindContext ctx = new MyBatisBindContext("p");
 * String p1 = ctx.bindValue(100);
 * }</pre>
 */
public class MyBatisBindContext implements BindContext {
    private final List<Object> params = new ArrayList<Object>();
    private final String paramPrefix;

    /**
     * Creates a MyBatis bind context with default prefix.
     */
    public MyBatisBindContext() {
        this("param");
    }

    /**
     * Creates a MyBatis bind context with custom prefix.
     *
     * @param paramPrefix parameter prefix
     */
    public MyBatisBindContext(String paramPrefix) {
        this.paramPrefix = paramPrefix == null || paramPrefix.length() == 0 ? "param" : paramPrefix;
    }

    /**
     * Clears all bound parameters.
     */
    public void clear() {
        params.clear();
    }

    /**
     * Binds a value and returns MyBatis placeholder.
     *
     * @param value value to bind
     * @return placeholder
     */
    public String bindValue(Object value) {
        params.add(value);
        return "#{" + paramPrefix + "[" + (params.size() - 1) + "]}";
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
