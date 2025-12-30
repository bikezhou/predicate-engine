package top.gameoran.predicate_engine.example;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import top.gameoran.predicate_engine.compiler.CompiledQuery;
import top.gameoran.predicate_engine.compiler.QuerySqlCompiler;
import top.gameoran.predicate_engine.context.CompileContext;
import top.gameoran.predicate_engine.context.JdbcBindContext;
import top.gameoran.predicate_engine.context.MyBatisBindContext;
import top.gameoran.predicate_engine.mapping.DictValueMapper;
import top.gameoran.predicate_engine.mapping.LikePatternMapper;
import top.gameoran.predicate_engine.mapping.ValueMapper;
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
import top.gameoran.predicate_engine.registry.WhiteListFieldRegistry;
import top.gameoran.predicate_engine.registry.WhiteListFromRegistry;
import top.gameoran.predicate_engine.value.FieldRefValue;
import top.gameoran.predicate_engine.value.ListValue;
import top.gameoran.predicate_engine.value.ScalarValue;
import top.gameoran.predicate_engine.value.ValueExpr;

public class PredicateEngineExample {
    public static void main(String[] args) {
        FieldRegistry registry = buildRegistry();
        FromRegistry fromRegistry = buildFromRegistry();

        testComparisonOps(registry);
        testListAndBetween(registry);
        testFieldRef(registry);
        testLogic(registry);
        testExists(registry, fromRegistry);
        testComplexNestedJdbc(registry, fromRegistry);
        testDeepNestedJdbc(registry, fromRegistry);
        testMyBatisComparisonOps(registry);
        testMyBatisListAndBetween(registry);
        testMyBatisFieldRef(registry);
        testMyBatisLogic(registry);
        testMyBatisExists(registry, fromRegistry);
        testComplexNestedMyBatis(registry, fromRegistry);
        testDeepNestedMyBatis(registry, fromRegistry);

        System.out.println("All predicateengine checks passed.");
    }

    private static FieldRegistry buildRegistry() {
        Map<String, FieldMeta> fields = new HashMap<String, FieldMeta>();
        Map<String, FieldMeta> refs = new HashMap<String, FieldMeta>();

        fields.put("name", new FieldMeta("name", "t.name", new LikePatternMapper()));

        Map<String, Object> statusDict = new HashMap<String, Object>();
        statusDict.put("enabled", 1);
        statusDict.put("disabled", 0);
        ValueMapper statusMapper = new DictValueMapper(statusDict, true);
        fields.put("status", new FieldMeta("status", "t.status", statusMapper));

        fields.put("age", new FieldMeta("age", "t.age", null));
        fields.put("score", new FieldMeta("score", "t.score", null));
        fields.put("salary", new FieldMeta("salary", "t.salary", null));
        fields.put("deleted", new FieldMeta("deleted", "t.deleted", null));
        fields.put("created_at", new FieldMeta("created_at", "t.created_at", null));
        fields.put("id", new FieldMeta("id", "t.id", null));
        fields.put("user_id", new FieldMeta("user_id", "o.user_id", null));
        fields.put("order_age", new FieldMeta("order_age", "o.age", null));
        fields.put("pay_user_id", new FieldMeta("pay_user_id", "p.user_id", null));
        fields.put("amount", new FieldMeta("amount", "p.amount", null));

        refs.put("age_ref", new FieldMeta("age_ref", "r.age", null));
        refs.put("id_ref", new FieldMeta("id_ref", "t.id", null));

        return new WhiteListFieldRegistry(fields, refs);
    }

    private static FromRegistry buildFromRegistry() {
        Map<String, FromMeta> fromMap = new HashMap<String, FromMeta>();
        fromMap.put("orders", new FromMeta("orders", "orders o"));
        fromMap.put("payments", new FromMeta("payments", "payments p"));
        return new WhiteListFromRegistry(fromMap);
    }

    private static void testComparisonOps(FieldRegistry registry) {
        CompileContext ctx = new CompileContext(new JdbcBindContext());
        QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, registry);

        assertSql(compiler.compile(new ComparisonPredicate(
                "age", ComparisonOp.EQ, ScalarValue.ofNumber(18))),
                "t.age = ?", list(18));

        assertSql(compiler.compile(new ComparisonPredicate(
                "age", ComparisonOp.NE, ScalarValue.ofNumber(18))),
                "t.age <> ?", list(18));

        assertSql(compiler.compile(new ComparisonPredicate(
                "age", ComparisonOp.GT, ScalarValue.ofNumber(18))),
                "t.age > ?", list(18));

        assertSql(compiler.compile(new ComparisonPredicate(
                "age", ComparisonOp.GE, ScalarValue.ofNumber(18))),
                "t.age >= ?", list(18));

        assertSql(compiler.compile(new ComparisonPredicate(
                "age", ComparisonOp.LT, ScalarValue.ofNumber(18))),
                "t.age < ?", list(18));

        assertSql(compiler.compile(new ComparisonPredicate(
                "age", ComparisonOp.LE, ScalarValue.ofNumber(18))),
                "t.age <= ?", list(18));

        assertSql(compiler.compile(new ComparisonPredicate(
                "name", ComparisonOp.LIKE, ScalarValue.ofString("abc"))),
                "t.name LIKE ?", list("%abc%"));

        assertSql(compiler.compile(new ComparisonPredicate(
                "name", ComparisonOp.NOT_LIKE, ScalarValue.ofString("xyz"))),
                "t.name NOT LIKE ?", list("%xyz%"));

        assertSql(compiler.compile(new ComparisonPredicate(
                "created_at", ComparisonOp.IS_NULL, ScalarValue.ofString("ignored"))),
                "t.created_at IS NULL", list());

        assertSql(compiler.compile(new ComparisonPredicate(
                "created_at", ComparisonOp.IS_NOT_NULL, ScalarValue.ofString("ignored"))),
                "t.created_at IS NOT NULL", list());

        assertSql(compiler.compile(new ComparisonPredicate(
                "status", ComparisonOp.EQ, ScalarValue.ofString("enabled"))),
                "t.status = ?", list(1));
    }

    private static void testListAndBetween(FieldRegistry registry) {
        CompileContext ctx = new CompileContext(new JdbcBindContext());
        QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, registry);

        List<ScalarValue> items = new ArrayList<ScalarValue>();
        items.add(ScalarValue.ofNumber(10));
        items.add(ScalarValue.ofNumber(20));
        items.add(ScalarValue.ofNumber(30));
        ValueExpr listValue = new ListValue(items);

        assertSql(compiler.compile(new ComparisonPredicate(
                "score", ComparisonOp.IN, listValue)),
                "t.score IN (?, ?, ?)", list(10, 20, 30));

        assertSql(compiler.compile(new ComparisonPredicate(
                "score", ComparisonOp.NOT_IN, listValue)),
                "t.score NOT IN (?, ?, ?)", list(10, 20, 30));

        List<ScalarValue> betweenItems = new ArrayList<ScalarValue>();
        betweenItems.add(ScalarValue.ofNumber(1000));
        betweenItems.add(ScalarValue.ofNumber(2000));
        ValueExpr betweenValue = new ListValue(betweenItems);

        assertSql(compiler.compile(new ComparisonPredicate(
                "salary", ComparisonOp.BETWEEN, betweenValue)),
                "t.salary BETWEEN ? AND ?", list(1000, 2000));

        assertSql(compiler.compile(new ComparisonPredicate(
                "salary", ComparisonOp.NOT_BETWEEN, betweenValue)),
                "t.salary NOT BETWEEN ? AND ?", list(1000, 2000));
    }

    private static void testFieldRef(FieldRegistry registry) {
        CompileContext ctx = new CompileContext(new JdbcBindContext());
        QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, registry);

        assertSql(compiler.compile(new ComparisonPredicate(
                "age", ComparisonOp.EQ, new FieldRefValue("age_ref"))),
                "t.age = r.age", list());
    }

    private static void testLogic(FieldRegistry registry) {
        CompileContext ctx = new CompileContext(new JdbcBindContext());
        QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, registry);

        List<Predicate> items = new ArrayList<Predicate>();
        items.add(new ComparisonPredicate("age", ComparisonOp.GT, ScalarValue.ofNumber(18)));
        items.add(new ComparisonPredicate("status", ComparisonOp.EQ, ScalarValue.ofString("enabled")));

        Predicate andPredicate = new LogicPredicate(LogicOp.AND, items);
        assertSql(compiler.compile(andPredicate),
                "(t.age > ? AND t.status = ?)", list(18, 1));

        List<Predicate> orItems = new ArrayList<Predicate>();
        orItems.add(new ComparisonPredicate("age", ComparisonOp.LT, ScalarValue.ofNumber(6)));
        orItems.add(new ComparisonPredicate("deleted", ComparisonOp.EQ, ScalarValue.ofBoolean(false)));

        Predicate orPredicate = new LogicPredicate(LogicOp.OR, orItems);
        assertSql(compiler.compile(orPredicate),
                "(t.age < ? OR t.deleted = ?)", list(6, false));

        List<Predicate> notItems = new ArrayList<Predicate>();
        notItems.add(orPredicate);
        Predicate notPredicate = new LogicPredicate(LogicOp.NOT, notItems);
        assertSql(compiler.compile(notPredicate),
                "NOT (t.age < ? OR t.deleted = ?)", list(6, false));
    }

    private static void testExists(FieldRegistry registry, FromRegistry fromRegistry) {
        CompileContext ctx = new CompileContext(new JdbcBindContext());
        QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, registry, fromRegistry);

        List<Predicate> items = new ArrayList<Predicate>();
        items.add(new ComparisonPredicate("user_id", ComparisonOp.EQ, new FieldRefValue("id_ref")));
        items.add(new ComparisonPredicate("age", ComparisonOp.GT, ScalarValue.ofNumber(30)));
        Predicate inner = new LogicPredicate(LogicOp.AND, items);
        Predicate exists = new ExistsPredicate(ExistsOp.EXISTS, "orders", inner);
        assertSql(compiler.compile(exists),
                "EXISTS (SELECT 1 FROM orders o WHERE (o.user_id = t.id AND t.age > ?))", list(30));

        Predicate notExists = new ExistsPredicate(ExistsOp.NOT_EXISTS, "orders", inner);
        assertSql(compiler.compile(notExists),
                "NOT EXISTS (SELECT 1 FROM orders o WHERE (o.user_id = t.id AND t.age > ?))", list(30));
    }

    private static void testComplexNestedJdbc(FieldRegistry registry, FromRegistry fromRegistry) {
        CompileContext ctx = new CompileContext(new JdbcBindContext());
        QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, registry, fromRegistry);

        List<Predicate> orItems = new ArrayList<Predicate>();
        orItems.add(new ComparisonPredicate("age", ComparisonOp.GT, ScalarValue.ofNumber(30)));
        List<Predicate> notItems = new ArrayList<Predicate>();
        notItems.add(new ComparisonPredicate("status", ComparisonOp.EQ, ScalarValue.ofString("disabled")));
        orItems.add(new LogicPredicate(LogicOp.NOT, notItems));
        Predicate topOr = new LogicPredicate(LogicOp.OR, orItems);

        List<ScalarValue> scoreItems = new ArrayList<ScalarValue>();
        scoreItems.add(ScalarValue.ofNumber(80));
        scoreItems.add(ScalarValue.ofNumber(90));
        Predicate scoreIn = new ComparisonPredicate("score", ComparisonOp.IN, new ListValue(scoreItems));
        Predicate nameLike = new ComparisonPredicate("name", ComparisonOp.LIKE, ScalarValue.ofString("vip"));
        List<Predicate> existsOrItems = new ArrayList<Predicate>();
        existsOrItems.add(scoreIn);
        existsOrItems.add(nameLike);
        Predicate existsOr = new LogicPredicate(LogicOp.OR, existsOrItems);

        List<Predicate> existsAndItems = new ArrayList<Predicate>();
        existsAndItems.add(new ComparisonPredicate("user_id", ComparisonOp.EQ, new FieldRefValue("id_ref")));
        existsAndItems.add(existsOr);
        Predicate existsWhere = new LogicPredicate(LogicOp.AND, existsAndItems);
        Predicate exists = new ExistsPredicate(ExistsOp.EXISTS, "orders", existsWhere);

        List<Predicate> notExistsItems = new ArrayList<Predicate>();
        notExistsItems.add(new ComparisonPredicate("user_id", ComparisonOp.EQ, new FieldRefValue("id_ref")));
        notExistsItems.add(new ComparisonPredicate("deleted", ComparisonOp.EQ, ScalarValue.ofBoolean(false)));
        Predicate notExistsWhere = new LogicPredicate(LogicOp.AND, notExistsItems);
        Predicate notExists = new ExistsPredicate(ExistsOp.NOT_EXISTS, "orders", notExistsWhere);

        List<ScalarValue> salaryItems = new ArrayList<ScalarValue>();
        salaryItems.add(ScalarValue.ofNumber(1000));
        salaryItems.add(ScalarValue.ofNumber(5000));
        Predicate salaryBetween = new ComparisonPredicate("salary", ComparisonOp.BETWEEN,
                new ListValue(salaryItems));
        Predicate ageRef = new ComparisonPredicate("age", ComparisonOp.EQ, new FieldRefValue("age_ref"));

        List<Predicate> topItems = new ArrayList<Predicate>();
        topItems.add(topOr);
        topItems.add(exists);
        topItems.add(notExists);
        topItems.add(salaryBetween);
        topItems.add(ageRef);

        Predicate top = new LogicPredicate(LogicOp.AND, topItems);

        assertSql(compiler.compile(top),
                "((t.age > ? OR NOT (t.status = ?)) AND "
                        + "EXISTS (SELECT 1 FROM orders o WHERE (o.user_id = t.id AND (t.score IN (?, ?) OR t.name LIKE ?))) "
                        + "AND NOT EXISTS (SELECT 1 FROM orders o WHERE (o.user_id = t.id AND t.deleted = ?)) "
                        + "AND t.salary BETWEEN ? AND ? AND t.age = r.age)",
                list(30, 0, 80, 90, "%vip%", false, 1000, 5000));
    }

    private static void testDeepNestedJdbc(FieldRegistry registry, FromRegistry fromRegistry) {
        CompileContext ctx = new CompileContext(new JdbcBindContext());
        QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, registry, fromRegistry);

        List<Predicate> paymentItems = new ArrayList<Predicate>();
        paymentItems.add(new ComparisonPredicate("pay_user_id", ComparisonOp.EQ, new FieldRefValue("id_ref")));
        List<ScalarValue> amountItems = new ArrayList<ScalarValue>();
        amountItems.add(ScalarValue.ofNumber(100));
        amountItems.add(ScalarValue.ofNumber(500));
        paymentItems.add(new ComparisonPredicate("amount", ComparisonOp.BETWEEN, new ListValue(amountItems)));
        Predicate paymentWhere = new LogicPredicate(LogicOp.AND, paymentItems);
        Predicate paymentExists = new ExistsPredicate(ExistsOp.EXISTS, "payments", paymentWhere);

        List<Predicate> orderItems = new ArrayList<Predicate>();
        orderItems.add(new ComparisonPredicate("user_id", ComparisonOp.EQ, new FieldRefValue("id_ref")));
        orderItems.add(new ComparisonPredicate("order_age", ComparisonOp.GT, ScalarValue.ofNumber(30)));
        orderItems.add(paymentExists);
        List<ScalarValue> scoreItems = new ArrayList<ScalarValue>();
        scoreItems.add(ScalarValue.ofNumber(90));
        scoreItems.add(ScalarValue.ofNumber(95));
        orderItems.add(new ComparisonPredicate("score", ComparisonOp.IN, new ListValue(scoreItems)));
        Predicate orderWhere = new LogicPredicate(LogicOp.AND, orderItems);
        Predicate orderExists = new ExistsPredicate(ExistsOp.EXISTS, "orders", orderWhere);

        List<Predicate> orItems = new ArrayList<Predicate>();
        orItems.add(new ComparisonPredicate("deleted", ComparisonOp.EQ, ScalarValue.ofBoolean(true)));
        orItems.add(new ComparisonPredicate("name", ComparisonOp.LIKE, ScalarValue.ofString("bad")));
        List<Predicate> notItems = new ArrayList<Predicate>();
        notItems.add(new LogicPredicate(LogicOp.OR, orItems));
        Predicate notClause = new LogicPredicate(LogicOp.NOT, notItems);

        List<Predicate> topItems = new ArrayList<Predicate>();
        topItems.add(new ComparisonPredicate("status", ComparisonOp.EQ, ScalarValue.ofString("enabled")));
        topItems.add(orderExists);
        topItems.add(notClause);
        Predicate top = new LogicPredicate(LogicOp.AND, topItems);

        assertSql(compiler.compile(top),
                "(t.status = ? AND EXISTS (SELECT 1 FROM orders o WHERE (o.user_id = t.id AND o.age > ? AND "
                        + "EXISTS (SELECT 1 FROM payments p WHERE (p.user_id = t.id AND p.amount BETWEEN ? AND ?)) "
                        + "AND t.score IN (?, ?))) AND NOT (t.deleted = ? OR t.name LIKE ?))",
                list(1, 30, 100, 500, 90, 95, true, "%bad%"));
    }

    private static void testMyBatisComparisonOps(FieldRegistry registry) {
        CompileContext ctx = new CompileContext(new MyBatisBindContext());
        QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, registry);

        assertSql(compiler.compile(new ComparisonPredicate(
                "age", ComparisonOp.EQ, ScalarValue.ofNumber(18))),
                "t.age = #{param[0]}", list(18));

        assertSql(compiler.compile(new ComparisonPredicate(
                "age", ComparisonOp.NE, ScalarValue.ofNumber(18))),
                "t.age <> #{param[0]}", list(18));

        assertSql(compiler.compile(new ComparisonPredicate(
                "age", ComparisonOp.GT, ScalarValue.ofNumber(18))),
                "t.age > #{param[0]}", list(18));

        assertSql(compiler.compile(new ComparisonPredicate(
                "age", ComparisonOp.GE, ScalarValue.ofNumber(18))),
                "t.age >= #{param[0]}", list(18));

        assertSql(compiler.compile(new ComparisonPredicate(
                "age", ComparisonOp.LT, ScalarValue.ofNumber(18))),
                "t.age < #{param[0]}", list(18));

        assertSql(compiler.compile(new ComparisonPredicate(
                "age", ComparisonOp.LE, ScalarValue.ofNumber(18))),
                "t.age <= #{param[0]}", list(18));

        assertSql(compiler.compile(new ComparisonPredicate(
                "name", ComparisonOp.LIKE, ScalarValue.ofString("abc"))),
                "t.name LIKE #{param[0]}", list("%abc%"));

        assertSql(compiler.compile(new ComparisonPredicate(
                "name", ComparisonOp.NOT_LIKE, ScalarValue.ofString("xyz"))),
                "t.name NOT LIKE #{param[0]}", list("%xyz%"));

        assertSql(compiler.compile(new ComparisonPredicate(
                "created_at", ComparisonOp.IS_NULL, ScalarValue.ofString("ignored"))),
                "t.created_at IS NULL", list());

        assertSql(compiler.compile(new ComparisonPredicate(
                "created_at", ComparisonOp.IS_NOT_NULL, ScalarValue.ofString("ignored"))),
                "t.created_at IS NOT NULL", list());

        assertSql(compiler.compile(new ComparisonPredicate(
                "status", ComparisonOp.EQ, ScalarValue.ofString("enabled"))),
                "t.status = #{param[0]}", list(1));
    }

    private static void testMyBatisListAndBetween(FieldRegistry registry) {
        CompileContext ctx = new CompileContext(new MyBatisBindContext());
        QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, registry);

        List<ScalarValue> items = new ArrayList<ScalarValue>();
        items.add(ScalarValue.ofNumber(10));
        items.add(ScalarValue.ofNumber(20));
        items.add(ScalarValue.ofNumber(30));
        ValueExpr listValue = new ListValue(items);

        assertSql(compiler.compile(new ComparisonPredicate(
                "score", ComparisonOp.IN, listValue)),
                "t.score IN (#{param[0]}, #{param[1]}, #{param[2]})", list(10, 20, 30));

        assertSql(compiler.compile(new ComparisonPredicate(
                "score", ComparisonOp.NOT_IN, listValue)),
                "t.score NOT IN (#{param[0]}, #{param[1]}, #{param[2]})", list(10, 20, 30));

        List<ScalarValue> betweenItems = new ArrayList<ScalarValue>();
        betweenItems.add(ScalarValue.ofNumber(1000));
        betweenItems.add(ScalarValue.ofNumber(2000));
        ValueExpr betweenValue = new ListValue(betweenItems);

        assertSql(compiler.compile(new ComparisonPredicate(
                "salary", ComparisonOp.BETWEEN, betweenValue)),
                "t.salary BETWEEN #{param[0]} AND #{param[1]}", list(1000, 2000));

        assertSql(compiler.compile(new ComparisonPredicate(
                "salary", ComparisonOp.NOT_BETWEEN, betweenValue)),
                "t.salary NOT BETWEEN #{param[0]} AND #{param[1]}", list(1000, 2000));
    }

    private static void testMyBatisFieldRef(FieldRegistry registry) {
        CompileContext ctx = new CompileContext(new MyBatisBindContext());
        QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, registry);

        assertSql(compiler.compile(new ComparisonPredicate(
                "age", ComparisonOp.EQ, new FieldRefValue("age_ref"))),
                "t.age = r.age", list());
    }

    private static void testMyBatisLogic(FieldRegistry registry) {
        CompileContext ctx = new CompileContext(new MyBatisBindContext());
        QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, registry);

        List<Predicate> items = new ArrayList<Predicate>();
        items.add(new ComparisonPredicate("age", ComparisonOp.GT, ScalarValue.ofNumber(18)));
        items.add(new ComparisonPredicate("status", ComparisonOp.EQ, ScalarValue.ofString("enabled")));

        Predicate andPredicate = new LogicPredicate(LogicOp.AND, items);
        assertSql(compiler.compile(andPredicate),
                "(t.age > #{param[0]} AND t.status = #{param[1]})", list(18, 1));

        List<Predicate> orItems = new ArrayList<Predicate>();
        orItems.add(new ComparisonPredicate("age", ComparisonOp.LT, ScalarValue.ofNumber(6)));
        orItems.add(new ComparisonPredicate("deleted", ComparisonOp.EQ, ScalarValue.ofBoolean(false)));

        Predicate orPredicate = new LogicPredicate(LogicOp.OR, orItems);
        assertSql(compiler.compile(orPredicate),
                "(t.age < #{param[0]} OR t.deleted = #{param[1]})", list(6, false));

        List<Predicate> notItems = new ArrayList<Predicate>();
        notItems.add(orPredicate);
        Predicate notPredicate = new LogicPredicate(LogicOp.NOT, notItems);
        assertSql(compiler.compile(notPredicate),
                "NOT (t.age < #{param[0]} OR t.deleted = #{param[1]})", list(6, false));
    }

    private static void testMyBatisExists(FieldRegistry registry, FromRegistry fromRegistry) {
        CompileContext ctx = new CompileContext(new MyBatisBindContext());
        QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, registry, fromRegistry);

        List<Predicate> items = new ArrayList<Predicate>();
        items.add(new ComparisonPredicate("user_id", ComparisonOp.EQ, new FieldRefValue("id_ref")));
        items.add(new ComparisonPredicate("age", ComparisonOp.GT, ScalarValue.ofNumber(30)));
        Predicate inner = new LogicPredicate(LogicOp.AND, items);
        Predicate exists = new ExistsPredicate(ExistsOp.EXISTS, "orders", inner);
        assertSql(compiler.compile(exists),
                "EXISTS (SELECT 1 FROM orders o WHERE (o.user_id = t.id AND t.age > #{param[0]}))",
                list(30));

        Predicate notExists = new ExistsPredicate(ExistsOp.NOT_EXISTS, "orders", inner);
        assertSql(compiler.compile(notExists),
                "NOT EXISTS (SELECT 1 FROM orders o WHERE (o.user_id = t.id AND t.age > #{param[0]}))",
                list(30));
    }

    private static void testComplexNestedMyBatis(FieldRegistry registry, FromRegistry fromRegistry) {
        CompileContext ctx = new CompileContext(new MyBatisBindContext());
        QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, registry, fromRegistry);

        List<Predicate> orItems = new ArrayList<Predicate>();
        orItems.add(new ComparisonPredicate("age", ComparisonOp.GT, ScalarValue.ofNumber(30)));
        List<Predicate> notItems = new ArrayList<Predicate>();
        notItems.add(new ComparisonPredicate("status", ComparisonOp.EQ, ScalarValue.ofString("disabled")));
        orItems.add(new LogicPredicate(LogicOp.NOT, notItems));
        Predicate topOr = new LogicPredicate(LogicOp.OR, orItems);

        List<ScalarValue> scoreItems = new ArrayList<ScalarValue>();
        scoreItems.add(ScalarValue.ofNumber(80));
        scoreItems.add(ScalarValue.ofNumber(90));
        Predicate scoreIn = new ComparisonPredicate("score", ComparisonOp.IN, new ListValue(scoreItems));
        Predicate nameLike = new ComparisonPredicate("name", ComparisonOp.LIKE, ScalarValue.ofString("vip"));
        List<Predicate> existsOrItems = new ArrayList<Predicate>();
        existsOrItems.add(scoreIn);
        existsOrItems.add(nameLike);
        Predicate existsOr = new LogicPredicate(LogicOp.OR, existsOrItems);

        List<Predicate> existsAndItems = new ArrayList<Predicate>();
        existsAndItems.add(new ComparisonPredicate("user_id", ComparisonOp.EQ, new FieldRefValue("id_ref")));
        existsAndItems.add(existsOr);
        Predicate existsWhere = new LogicPredicate(LogicOp.AND, existsAndItems);
        Predicate exists = new ExistsPredicate(ExistsOp.EXISTS, "orders", existsWhere);

        List<Predicate> notExistsItems = new ArrayList<Predicate>();
        notExistsItems.add(new ComparisonPredicate("user_id", ComparisonOp.EQ, new FieldRefValue("id_ref")));
        notExistsItems.add(new ComparisonPredicate("deleted", ComparisonOp.EQ, ScalarValue.ofBoolean(false)));
        Predicate notExistsWhere = new LogicPredicate(LogicOp.AND, notExistsItems);
        Predicate notExists = new ExistsPredicate(ExistsOp.NOT_EXISTS, "orders", notExistsWhere);

        List<ScalarValue> salaryItems = new ArrayList<ScalarValue>();
        salaryItems.add(ScalarValue.ofNumber(1000));
        salaryItems.add(ScalarValue.ofNumber(5000));
        Predicate salaryBetween = new ComparisonPredicate("salary", ComparisonOp.BETWEEN,
                new ListValue(salaryItems));
        Predicate ageRef = new ComparisonPredicate("age", ComparisonOp.EQ, new FieldRefValue("age_ref"));

        List<Predicate> topItems = new ArrayList<Predicate>();
        topItems.add(topOr);
        topItems.add(exists);
        topItems.add(notExists);
        topItems.add(salaryBetween);
        topItems.add(ageRef);

        Predicate top = new LogicPredicate(LogicOp.AND, topItems);

        assertSql(compiler.compile(top),
                "((t.age > #{param[0]} OR NOT (t.status = #{param[1]})) AND "
                        + "EXISTS (SELECT 1 FROM orders o WHERE (o.user_id = t.id AND (t.score IN (#{param[2]}, #{param[3]}) OR t.name LIKE #{param[4]}))) "
                        + "AND NOT EXISTS (SELECT 1 FROM orders o WHERE (o.user_id = t.id AND t.deleted = #{param[5]})) "
                        + "AND t.salary BETWEEN #{param[6]} AND #{param[7]} AND t.age = r.age)",
                list(30, 0, 80, 90, "%vip%", false, 1000, 5000));
    }

    private static void testDeepNestedMyBatis(FieldRegistry registry, FromRegistry fromRegistry) {
        CompileContext ctx = new CompileContext(new MyBatisBindContext());
        QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, registry, fromRegistry);

        List<Predicate> paymentItems = new ArrayList<Predicate>();
        paymentItems.add(new ComparisonPredicate("pay_user_id", ComparisonOp.EQ, new FieldRefValue("id_ref")));
        List<ScalarValue> amountItems = new ArrayList<ScalarValue>();
        amountItems.add(ScalarValue.ofNumber(100));
        amountItems.add(ScalarValue.ofNumber(500));
        paymentItems.add(new ComparisonPredicate("amount", ComparisonOp.BETWEEN, new ListValue(amountItems)));
        Predicate paymentWhere = new LogicPredicate(LogicOp.AND, paymentItems);
        Predicate paymentExists = new ExistsPredicate(ExistsOp.EXISTS, "payments", paymentWhere);

        List<Predicate> orderItems = new ArrayList<Predicate>();
        orderItems.add(new ComparisonPredicate("user_id", ComparisonOp.EQ, new FieldRefValue("id_ref")));
        orderItems.add(new ComparisonPredicate("order_age", ComparisonOp.GT, ScalarValue.ofNumber(30)));
        orderItems.add(paymentExists);
        List<ScalarValue> scoreItems = new ArrayList<ScalarValue>();
        scoreItems.add(ScalarValue.ofNumber(90));
        scoreItems.add(ScalarValue.ofNumber(95));
        orderItems.add(new ComparisonPredicate("score", ComparisonOp.IN, new ListValue(scoreItems)));
        Predicate orderWhere = new LogicPredicate(LogicOp.AND, orderItems);
        Predicate orderExists = new ExistsPredicate(ExistsOp.EXISTS, "orders", orderWhere);

        List<Predicate> orItems = new ArrayList<Predicate>();
        orItems.add(new ComparisonPredicate("deleted", ComparisonOp.EQ, ScalarValue.ofBoolean(true)));
        orItems.add(new ComparisonPredicate("name", ComparisonOp.LIKE, ScalarValue.ofString("bad")));
        List<Predicate> notItems = new ArrayList<Predicate>();
        notItems.add(new LogicPredicate(LogicOp.OR, orItems));
        Predicate notClause = new LogicPredicate(LogicOp.NOT, notItems);

        List<Predicate> topItems = new ArrayList<Predicate>();
        topItems.add(new ComparisonPredicate("status", ComparisonOp.EQ, ScalarValue.ofString("enabled")));
        topItems.add(orderExists);
        topItems.add(notClause);
        Predicate top = new LogicPredicate(LogicOp.AND, topItems);

        assertSql(compiler.compile(top),
                "(t.status = #{param[0]} AND EXISTS (SELECT 1 FROM orders o WHERE (o.user_id = t.id AND o.age > #{param[1]} AND "
                        + "EXISTS (SELECT 1 FROM payments p WHERE (p.user_id = t.id AND p.amount BETWEEN #{param[2]} AND #{param[3]})) "
                        + "AND t.score IN (#{param[4]}, #{param[5]}))) AND NOT (t.deleted = #{param[6]} OR t.name LIKE #{param[7]}))",
                list(1, 30, 100, 500, 90, 95, true, "%bad%"));
    }

    private static List<Object> list(Object... values) {
        List<Object> list = new ArrayList<Object>();
        if (values != null) {
            for (Object value : values) {
                list.add(value);
            }
        }
        return list;
    }

    private static void assertSql(CompiledQuery actual, String expectedSql, List<Object> expectedParams) {
        printCompiled(actual);
        if (!expectedSql.equals(actual.getSql())) {
            throw new IllegalStateException("SQL mismatch: " + actual.getSql());
        }
        if (!expectedParams.equals(actual.getParams())) {
            throw new IllegalStateException("Params mismatch: " + actual.getParams());
        }
    }

    private static void printCompiled(CompiledQuery compiled) {
        System.out.println("SQL: " + compiled.getSql());
        System.out.println("Params: " + compiled.getParams());
    }
}
