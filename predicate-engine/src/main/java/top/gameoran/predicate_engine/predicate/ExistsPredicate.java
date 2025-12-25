package top.gameoran.predicate_engine.predicate;

public class ExistsPredicate implements Predicate {
    private final ExistsOp op;
    private final String from;
    private final Predicate where;

    public ExistsPredicate(ExistsOp op, String from, Predicate where) {
        this.op = op;
        this.from = from;
        this.where = where;
    }

    public ExistsOp getOp() {
        return op;
    }

    public String getFrom() {
        return from;
    }

    public Predicate getWhere() {
        return where;
    }

    public PredicateKind kind() {
        return PredicateKind.EXISTS;
    }
}
