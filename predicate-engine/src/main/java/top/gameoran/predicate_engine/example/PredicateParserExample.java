package top.gameoran.predicate_engine.example;

import java.util.HashMap;
import java.util.Map;

import top.gameoran.predicate_engine.compiler.CompiledQuery;
import top.gameoran.predicate_engine.compiler.QuerySqlCompiler;
import top.gameoran.predicate_engine.context.CompileContext;
import top.gameoran.predicate_engine.context.JdbcBindContext;
import top.gameoran.predicate_engine.mapping.DictValueMapper;
import top.gameoran.predicate_engine.mapping.LikePatternMapper;
import top.gameoran.predicate_engine.mapping.ValueMapper;
import top.gameoran.predicate_engine.parser.JacksonPredicateParser;
import top.gameoran.predicate_engine.parser.JsonPredicateParser;
import top.gameoran.predicate_engine.parser.PredicateParser;
import top.gameoran.predicate_engine.predicate.Predicate;
import top.gameoran.predicate_engine.registry.FieldMeta;
import top.gameoran.predicate_engine.registry.FieldRegistry;
import top.gameoran.predicate_engine.registry.FromMeta;
import top.gameoran.predicate_engine.registry.FromRegistry;
import top.gameoran.predicate_engine.registry.WhiteListFieldRegistry;
import top.gameoran.predicate_engine.registry.WhiteListFromRegistry;

public class PredicateParserExample {
    public static void main(String[] args) {
        FieldRegistry fieldRegistry = buildFieldRegistry();
        FromRegistry fromRegistry = buildFromRegistry();
        JsonPredicateParser jsonparser = new JsonPredicateParser();
        JacksonPredicateParser jacksonParser = new JacksonPredicateParser();

        String json1 = "{\n"
                + "  \"op\":\"and\",\n"
                + "  \"items\":[\n"
                + "    {\"field\":\"name\",\"op\":\"like\",\"value\":\"abc\"},\n"
                + "    {\"op\":\"exists\",\"from\":\"orders\",\"where\":{\n"
                + "      \"op\":\"and\",\"items\":[\n"
                + "        {\"field\":\"user_id\",\"op\":\"eq\",\"value\":{\"ref\":\"id_ref\"}},\n"
                + "        {\"field\":\"age\",\"op\":\"gt\",\"value\":30}\n"
                + "      ]\n"
                + "    }}\n"
                + "  ]\n"
                + "}";
        parseAndCompile(jsonparser, fieldRegistry, fromRegistry, json1);
        parseAndCompile(jacksonParser, fieldRegistry, fromRegistry, json1);

        String json2 = "{\n"
                + "  \"op\":\"or\",\n"
                + "  \"items\":[\n"
                + "    {\"field\":\"status\",\"op\":\"eq\",\"value\":\"enabled\"},\n"
                + "    {\"op\":\"not\",\"items\":[\n"
                + "      {\"field\":\"score\",\"op\":\"between\",\"value\":[60,90]}\n"
                + "    ]}\n"
                + "  ]\n"
                + "}";
        parseAndCompile(jsonparser, fieldRegistry, fromRegistry, json2);
        parseAndCompile(jacksonParser, fieldRegistry, fromRegistry, json2);

        String json3 = "{\n"
                + "  \"op\":\"and\",\n"
                + "  \"items\":[\n"
                + "    {\"field\":\"created_at\",\"op\":\"is_not_null\"},\n"
                + "    {\"op\":\"not_exists\",\"from\":\"payments\",\"where\":{\n"
                + "      \"op\":\"or\",\"items\":[\n"
                + "        {\"field\":\"user_id\",\"op\":\"eq\",\"value\":{\"ref\":\"id_ref\"}},\n"
                + "        {\"field\":\"amount\",\"op\":\"in\",\"value\":[100,200,300]}\n"
                + "      ]\n"
                + "    }}\n"
                + "  ]\n"
                + "}";
        parseAndCompile(jsonparser, fieldRegistry, fromRegistry, json3);
        parseAndCompile(jacksonParser, fieldRegistry, fromRegistry, json3);

        String json4 = "{\n"
                + "  \"op\":\"or\",\n"
                + "  \"items\":[\n"
                + "    {\"field\":\"name\",\"op\":\"like\",\"value\":\"vip\"},\n"
                + "    {\"op\":\"and\",\"items\":[\n"
                + "      {\"field\":\"score\",\"op\":\"not in\",\"value\":[60,70]},\n"
                + "      {\"field\":\"created_at\",\"op\":\"is_not_null\"}\n"
                + "    ]}\n"
                + "  ]\n"
                + "}";
        parseAndCompile(jsonparser, fieldRegistry, fromRegistry, json4);
        parseAndCompile(jacksonParser, fieldRegistry, fromRegistry, json4);

        String json5 = "{\n"
                + "  \"op\":\"and\",\n"
                + "  \"items\":[\n"
                + "    {\"field\":\"status\",\"op\":\"=\",\"value\":{\"type\":\"string\",\"value\":\"enabled\"}},\n"
                + "    {\"op\":\"not\",\"item\":{\n"
                + "      \"field\":\"deleted\",\"op\":\"eq\",\"value\":{\"type\":\"boolean\",\"value\":true}\n"
                + "    }},\n"
                + "    {\"op\":\"exists\",\"from\":\"orders\",\"where\":{\n"
                + "      \"op\":\"and\",\"items\":[\n"
                + "        {\"field\":\"user_id\",\"op\":\"eq\",\"value\":{\"ref\":\"id_ref\"}},\n"
                + "        {\"field\":\"order_age\",\"op\":\">\",\"value\":{\"type\":\"number\",\"value\":30}},\n"
                + "        {\"op\":\"exists\",\"from\":\"payments\",\"where\":{\n"
                + "          \"op\":\"and\",\"items\":[\n"
                + "            {\"field\":\"pay_user_id\",\"op\":\"eq\",\"value\":{\"ref\":\"id_ref\"}},\n"
                + "            {\"field\":\"amount\",\"op\":\"between\",\"value\":{\"type\":\"list\",\"value\":[100,500]}}\n"
                + "          ]\n"
                + "        }}\n"
                + "      ]\n"
                + "    }}\n"
                + "  ]\n"
                + "}";
        parseAndCompile(jsonparser, fieldRegistry, fromRegistry, json5);
        parseAndCompile(jacksonParser, fieldRegistry, fromRegistry, json5);
    }

    private static void parseAndCompile(PredicateParser parser, FieldRegistry fieldRegistry,
            FromRegistry fromRegistry, String json) {
        Predicate predicate = parser.parse(json);
        CompileContext ctx = new CompileContext(new JdbcBindContext());
        QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, fieldRegistry, fromRegistry);
        CompiledQuery compiled = compiler.compile(predicate);
        System.out.println("JSON: " + json);
        System.out.println("Parser: " + parser.getClass().getSimpleName());
        System.out.println("FromRegistry: enabled (compile-time mapping)");
        System.out.println("SQL: " + compiled.getSql());
        System.out.println("Params: " + compiled.getParams());
        System.out.println("---");
    }

    private static FieldRegistry buildFieldRegistry() {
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
        fields.put("created_at", new FieldMeta("created_at", "t.created_at", null));
        fields.put("id", new FieldMeta("id", "t.id", null));
        fields.put("user_id", new FieldMeta("user_id", "o.user_id", null));
        fields.put("amount", new FieldMeta("amount", "p.amount", null));
        fields.put("deleted", new FieldMeta("deleted", "t.deleted", null));
        fields.put("order_age", new FieldMeta("order_age", "o.age", null));
        fields.put("pay_user_id", new FieldMeta("pay_user_id", "p.user_id", null));

        refs.put("id_ref", new FieldMeta("id_ref", "t.id", null));

        return new WhiteListFieldRegistry(fields, refs);
    }

    private static FromRegistry buildFromRegistry() {
        Map<String, FromMeta> fromMap = new HashMap<String, FromMeta>();
        fromMap.put("orders", new FromMeta("orders", "orders o"));
        fromMap.put("payments", new FromMeta("payments", "payments p"));
        return new WhiteListFromRegistry(fromMap);
    }
}
