package top.gameoran.predicate_engine.compiler;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Immutable compiled SQL with bound parameters.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * CompiledQuery query = compiler.compile(predicate);
 * String sql = query.getSql();
 * List<Object> params = query.getParams();
 * }</pre>
 */
public class CompiledQuery {
    private final String sql;
    private final List<Object> params;

    /**
     * Creates an immutable compiled query.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * CompiledQuery q = new CompiledQuery("t.age > ?", params);
     * }</pre>
     *
     * @param sql    sql string
     * @param params bound parameters
     */
    public CompiledQuery(String sql, List<Object> params) {
        this.sql = sql;
        this.params = params == null ? Collections.<Object>emptyList()
                : Collections.unmodifiableList(new ArrayList<Object>(params));
    }

    public String getSql() {
        return sql;
    }

    public List<Object> getParams() {
        return params;
    }
}
