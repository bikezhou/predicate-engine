package top.gameoran.predicate_engine.context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MyBatisBindContext implements BindContext {
    private final List<Object> params = new ArrayList<Object>();
    private final String paramPrefix;

    public MyBatisBindContext() {
        this("param");
    }

    public MyBatisBindContext(String paramPrefix) {
        this.paramPrefix = paramPrefix == null || paramPrefix.length() == 0 ? "param" : paramPrefix;
    }

    public void clear() {
        params.clear();
    }

    public String bindValue(Object value) {
        params.add(value);
        return "#{" + paramPrefix + params.size() + "}";
    }

    public List<Object> getParams() {
        return Collections.unmodifiableList(params);
    }
}
