package top.gameoran.predicate_engine.context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class JdbcBindContext implements BindContext {
    private final List<Object> params = new ArrayList<Object>();

    public void clear() {
        params.clear();
    }

    public String bindValue(Object value) {
        params.add(value);
        return "?";
    }

    public List<Object> getParams() {
        return Collections.unmodifiableList(params);
    }
}
