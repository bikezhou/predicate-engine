package top.gameoran.predicate_engine.compiler;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CompiledQuery {
    private final String sql;
    private final List<Object> params;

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
