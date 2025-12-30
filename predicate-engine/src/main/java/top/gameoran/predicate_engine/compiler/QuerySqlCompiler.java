package top.gameoran.predicate_engine.compiler;

import java.util.List;

import top.gameoran.predicate_engine.context.CompileContext;
import top.gameoran.predicate_engine.mapping.ValueMapper;
import top.gameoran.predicate_engine.mapping.ValueMappingContext;
import top.gameoran.predicate_engine.predicate.ComparisonOp;
import top.gameoran.predicate_engine.predicate.ComparisonPredicate;
import top.gameoran.predicate_engine.predicate.ExistsOp;
import top.gameoran.predicate_engine.predicate.ExistsPredicate;
import top.gameoran.predicate_engine.predicate.LogicOp;
import top.gameoran.predicate_engine.predicate.LogicPredicate;
import top.gameoran.predicate_engine.predicate.Predicate;
import top.gameoran.predicate_engine.registry.FieldMeta;
import top.gameoran.predicate_engine.registry.FieldRegistry;
import top.gameoran.predicate_engine.registry.FromMeta;
import top.gameoran.predicate_engine.registry.FromRegistry;
import top.gameoran.predicate_engine.value.FieldRefValue;
import top.gameoran.predicate_engine.value.ListValue;
import top.gameoran.predicate_engine.value.ScalarValue;
import top.gameoran.predicate_engine.value.ValueExpr;

/**
 * Compiles Predicate trees into SQL with placeholders and params.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, registry, fromRegistry);
 * CompiledQuery query = compiler.compile(predicate);
 * }</pre>
 * <p>
 * NOT predicates avoid redundant double parentheses in output.
 */
public class QuerySqlCompiler extends AbstractCompiler<CompiledQuery> {
    private final FromRegistry fromRegistry;
    private final boolean allowRawFrom;

    public QuerySqlCompiler(CompileContext context, FieldRegistry fieldRegistry) {
        super(context, fieldRegistry);
        this.fromRegistry = null;
        this.allowRawFrom = false;
    }

    public QuerySqlCompiler(CompileContext context, FieldRegistry fieldRegistry, FromRegistry fromRegistry) {
        this(context, fieldRegistry, fromRegistry, false);
    }

    public QuerySqlCompiler(CompileContext context, FieldRegistry fieldRegistry, FromRegistry fromRegistry,
            boolean allowRawFrom) {
        super(context, fieldRegistry);
        this.fromRegistry = fromRegistry;
        this.allowRawFrom = allowRawFrom;
    }

    /**
     * Compiles a Predicate to SQL and parameters.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * CompiledQuery q = compiler.compile(predicate);
     * }</pre>
     *
     * @param predicate predicate tree
     * @return compiled query
     */
    public CompiledQuery compile(Predicate predicate) {
        if (predicate == null) {
            throw new IllegalArgumentException("predicate is required");
        }
        context.getBindContext().clear();
        String sql = compilePredicate(predicate);
        return new CompiledQuery(sql, context.getBindContext().getParams());
    }

    private String compilePredicate(Predicate predicate) {
        if (predicate instanceof ComparisonPredicate) {
            return compileComparison((ComparisonPredicate) predicate);
        }
        if (predicate instanceof LogicPredicate) {
            return compileLogic((LogicPredicate) predicate);
        }
        if (predicate instanceof ExistsPredicate) {
            return compileExists((ExistsPredicate) predicate);
        }
        throw new IllegalArgumentException("Unsupported predicate: " + predicate.getClass().getName());
    }

    private String compileComparison(ComparisonPredicate predicate) {
        FieldMeta field = fieldRegistry.get(predicate.getField());
        if (field == null) {
            throw new IllegalArgumentException("Unknown field: " + predicate.getField());
        }
        String left = field.getColumn();
        ComparisonOp op = predicate.getOp();
        if (op == ComparisonOp.IS_NULL || op == ComparisonOp.IS_NOT_NULL) {
            return left + " " + opToSql(op);
        }

        ValueExpr valueExpr = predicate.getValue();
        if (valueExpr == null) {
            throw new IllegalArgumentException("Comparison value is required");
        }

        if (valueExpr instanceof FieldRefValue) {
            FieldRefValue refValue = (FieldRefValue) valueExpr;
            FieldMeta refField = fieldRegistry.getRef(refValue.getFieldRef());
            if (refField == null) {
                throw new IllegalArgumentException("Unknown field ref: " + refValue.getFieldRef());
            }
            return left + " " + opToSql(op) + " " + refField.getColumn();
        }

        if (valueExpr instanceof ListValue) {
            return compileListComparison(field, op, (ListValue) valueExpr, left);
        }

        if (valueExpr instanceof ScalarValue) {
            Object mapped = mapValue(field, op, valueExpr.raw());
            String placeholder = context.getBindContext().bindValue(mapped);
            return left + " " + opToSql(op) + " " + placeholder;
        }

        throw new IllegalArgumentException("Unsupported value expr: " + valueExpr.getClass().getName());
    }

    private String compileListComparison(FieldMeta field, ComparisonOp op, ListValue listValue, String left) {
        List<ScalarValue> items = listValue.getItems();
        if (items.isEmpty()) {
            throw new IllegalArgumentException("List value must not be empty");
        }
        if (op == ComparisonOp.BETWEEN || op == ComparisonOp.NOT_BETWEEN) {
            if (items.size() < 2) {
                throw new IllegalArgumentException("BETWEEN requires two values");
            }
            Object start = mapValue(field, op, items.get(0).raw());
            Object end = mapValue(field, op, items.get(1).raw());
            String first = context.getBindContext().bindValue(start);
            String second = context.getBindContext().bindValue(end);
            return left + " " + opToSql(op) + " " + first + " AND " + second;
        }

        if (op != ComparisonOp.IN && op != ComparisonOp.NOT_IN) {
            throw new IllegalArgumentException("List value only supports IN/NOT_IN/BETWEEN");
        }

        StringBuilder builder = new StringBuilder();
        builder.append(left).append(" ").append(opToSql(op)).append(" (");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            Object mapped = mapValue(field, op, items.get(i).raw());
            builder.append(context.getBindContext().bindValue(mapped));
        }
        builder.append(")");
        return builder.toString();
    }

    private String compileLogic(LogicPredicate predicate) {
        LogicOp op = predicate.getOp();
        List<Predicate> items = predicate.getItems();
        if (op == LogicOp.NOT) {
            if (items.size() != 1) {
                throw new IllegalArgumentException("NOT requires a single predicate");
            }
            String inner = compilePredicate(items.get(0));
            if (inner.startsWith("(") && inner.endsWith(")")) {
                return "NOT " + inner;
            }
            return "NOT (" + inner + ")";
        }
        if (items.isEmpty()) {
            throw new IllegalArgumentException(op + " requires at least one predicate");
        }
        String operator = op == LogicOp.AND ? " AND " : " OR ";
        StringBuilder builder = new StringBuilder();
        builder.append("(");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                builder.append(operator);
            }
            builder.append(compilePredicate(items.get(i)));
        }
        builder.append(")");
        return builder.toString();
    }

    private String compileExists(ExistsPredicate predicate) {
        String from = predicate.getFrom();
        if (from == null || from.length() == 0) {
            throw new IllegalArgumentException("from is required");
        }
        if (fromRegistry == null) {
            if (!allowRawFrom) {
                throw new IllegalArgumentException("fromRegistry is required");
            }
            return compileExistsSql(predicate, from);
        }
        FromMeta meta = fromRegistry.get(from);
        if (meta == null || meta.getFrom() == null || meta.getFrom().length() == 0) {
            throw new IllegalArgumentException("unknown from key: " + from);
        }
        from = meta.getFrom();
        return compileExistsSql(predicate, from);
    }

    private String compileExistsSql(ExistsPredicate predicate, String from) {
        Predicate where = predicate.getWhere();
        if (where == null) {
            throw new IllegalArgumentException("where is required");
        }
        StringBuilder builder = new StringBuilder();
        if (predicate.getOp() == ExistsOp.NOT_EXISTS) {
            builder.append("NOT ");
        }
        builder.append("EXISTS (SELECT 1 FROM ").append(from).append(" WHERE ");
        builder.append(compilePredicate(where));
        builder.append(")");
        return builder.toString();
    }

    private Object mapValue(FieldMeta field, ComparisonOp op, Object rawValue) {
        ValueMapper mapper = field.getMapper();
        if (mapper == null) {
            return rawValue;
        }
        return mapper.map(new ValueMappingContext(field, op, rawValue));
    }

    private String opToSql(ComparisonOp op) {
        switch (op) {
            case EQ:
                return "=";
            case NE:
                return "<>";
            case GT:
                return ">";
            case GE:
                return ">=";
            case LT:
                return "<";
            case LE:
                return "<=";
            case IN:
                return "IN";
            case NOT_IN:
                return "NOT IN";
            case LIKE:
                return "LIKE";
            case NOT_LIKE:
                return "NOT LIKE";
            case IS_NULL:
                return "IS NULL";
            case IS_NOT_NULL:
                return "IS NOT NULL";
            case BETWEEN:
                return "BETWEEN";
            case NOT_BETWEEN:
                return "NOT BETWEEN";
            default:
                throw new IllegalArgumentException("Unsupported op: " + op);
        }
    }
}
