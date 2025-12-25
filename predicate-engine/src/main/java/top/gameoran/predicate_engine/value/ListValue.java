package top.gameoran.predicate_engine.value;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ListValue extends ValueExpr {
    private final List<ScalarValue> items;

    public ListValue(List<ScalarValue> items) {
        this.items = items == null ? Collections.<ScalarValue>emptyList()
                : Collections.unmodifiableList(new ArrayList<ScalarValue>(items));
    }

    public List<ScalarValue> getItems() {
        return items;
    }

    public Object raw() {
        return items;
    }

    public ValueType type() {
        return ValueType.LIST;
    }
}
