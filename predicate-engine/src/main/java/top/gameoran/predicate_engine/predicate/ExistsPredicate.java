package top.gameoran.predicate_engine.predicate;

/**
 * EXISTS/NOT EXISTS predicate with FROM key and sub-where.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * Predicate p = new ExistsPredicate(ExistsOp.EXISTS, "orders", where);
 * }</pre>
 */
public class ExistsPredicate implements Predicate {
    private final ExistsOp op;
    private final String from;
    private final Predicate where;

    /**
     * Creates an EXISTS predicate.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * Predicate p = new ExistsPredicate(ExistsOp.EXISTS, "orders", where);
     * }</pre>
     *
     * @param op    exists op
     * @param from  from key
     * @param where where predicate
     */
    public ExistsPredicate(ExistsOp op, String from, Predicate where) {
        this.op = op;
        this.from = from;
        this.where = where;
    }

    /**
     * Returns exists operator.
     *
     * @return op
     */
    public ExistsOp getOp() {
        return op;
    }

    /**
     * Returns from key.
     *
     * @return from key
     */
    public String getFrom() {
        return from;
    }

    /**
     * Returns where predicate.
     *
     * @return predicate
     */
    public Predicate getWhere() {
        return where;
    }

    /**
     * Returns predicate kind EXISTS.
     *
     * @return predicate kind
     */
    public PredicateKind kind() {
        return PredicateKind.EXISTS;
    }
}
