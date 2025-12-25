package top.gameoran.predicate_engine.predicate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Logical predicate combining sub-predicates.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * Predicate p = new LogicPredicate(LogicOp.AND, items);
 * }</pre>
 */
public class LogicPredicate implements Predicate {
    private final LogicOp op;
    private final List<Predicate> items;

    /**
     * Creates a logic predicate.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * Predicate p = new LogicPredicate(LogicOp.AND, items);
     * }</pre>
     *
     * @param op    logic op
     * @param items predicate items
     */
    public LogicPredicate(LogicOp op, List<Predicate> items) {
        this.op = op;
        this.items = items == null ? Collections.<Predicate>emptyList()
                : Collections.unmodifiableList(new ArrayList<Predicate>(items));
    }

    /**
     * Returns logic operator.
     *
     * @return op
     */
    public LogicOp getOp() {
        return op;
    }

    /**
     * Returns predicate items.
     *
     * @return items
     */
    public List<Predicate> getItems() {
        return items;
    }

    /**
     * Returns predicate kind LOGIC.
     *
     * @return predicate kind
     */
    public PredicateKind kind() {
        return PredicateKind.LOGIC;
    }
}
