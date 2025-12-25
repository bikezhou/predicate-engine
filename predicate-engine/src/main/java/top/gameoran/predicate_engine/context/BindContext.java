package top.gameoran.predicate_engine.context;

import java.util.List;

public interface BindContext {
    void clear();

    String bindValue(Object value);

    List<Object> getParams();
}
