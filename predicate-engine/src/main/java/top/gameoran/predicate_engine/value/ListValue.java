package top.gameoran.predicate_engine.value;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * List value expression for IN/BETWEEN operations.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * ListValue value = new ListValue(items);
 * }</pre>
 */
public class ListValue extends ValueExpr {
    private final List<ScalarValue> items;

    /**
     * Creates a list value.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * ListValue value = new ListValue(items);
     * }</pre>
     *
     * @param items scalar items
     */
    public ListValue(List<ScalarValue> items) {
        this.items = items == null ? Collections.<ScalarValue>emptyList()
                : Collections.unmodifiableList(new ArrayList<ScalarValue>(items));
    }

    /**
     * Returns the list items.
     *
     * @return items
     */
    public List<ScalarValue> getItems() {
        return items;
    }

    /**
     * Returns raw list value.
     *
     * @return raw list
     */
    public Object raw() {
        return items;
    }

    /**
     * Returns value type LIST.
     *
     * @return value type
     */
    public ValueType type() {
        return ValueType.LIST;
    }
}
