package top.gameoran.predicate_engine.predicate;

import top.gameoran.predicate_engine.value.ValueExpr;

public class ComparisonPredicate implements Predicate {
    private final String field;
    private final ComparisonOp op;
    private final ValueExpr value;

    public ComparisonPredicate(String field, ComparisonOp op, ValueExpr value) {
        this.field = field;
        this.op = op;
        this.value = value;
    }

    public String getField() {
        return field;
    }

    public ComparisonOp getOp() {
        return op;
    }

    public ValueExpr getValue() {
        return value;
    }

    public PredicateKind kind() {
        return PredicateKind.COMPARISON;
    }
}
