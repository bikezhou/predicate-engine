package top.gameoran.predicate_engine.predicate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LogicPredicate implements Predicate {
    private final LogicOp op;
    private final List<Predicate> items;

    public LogicPredicate(LogicOp op, List<Predicate> items) {
        this.op = op;
        this.items = items == null ? Collections.<Predicate>emptyList()
                : Collections.unmodifiableList(new ArrayList<Predicate>(items));
    }

    public LogicOp getOp() {
        return op;
    }

    public List<Predicate> getItems() {
        return items;
    }

    public PredicateKind kind() {
        return PredicateKind.LOGIC;
    }
}
