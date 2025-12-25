package top.gameoran.predicate_engine.parser;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import top.gameoran.predicate_engine.predicate.ComparisonOp;
import top.gameoran.predicate_engine.predicate.ComparisonPredicate;
import top.gameoran.predicate_engine.predicate.ExistsOp;
import top.gameoran.predicate_engine.predicate.ExistsPredicate;
import top.gameoran.predicate_engine.predicate.LogicOp;
import top.gameoran.predicate_engine.predicate.LogicPredicate;
import top.gameoran.predicate_engine.predicate.Predicate;
import top.gameoran.predicate_engine.value.FieldRefValue;
import top.gameoran.predicate_engine.value.ListValue;
import top.gameoran.predicate_engine.value.ScalarValue;
import top.gameoran.predicate_engine.value.ValueExpr;
import top.gameoran.predicate_engine.value.ValueType;

/**
 * Lightweight JSON parser that builds Predicate trees.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * JsonPredicateParser parser = new JsonPredicateParser();
 * Predicate predicate = parser.parse(json);
 * }</pre>
 */
public class JsonPredicateParser implements PredicateParser {
    /**
     * Parses JSON into a Predicate tree.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * Predicate p = parser.parse(json);
     * }</pre>
     *
     * @param json json string
     * @return predicate
     */
    public Predicate parse(String json) {
        if (json == null) {
            throw new IllegalArgumentException("json is required");
        }
        Object root = new JsonReader(json).parseValue();
        return parsePredicate(root);
    }

    private Predicate parsePredicate(Object node) {
        if (!(node instanceof Map)) {
            throw new IllegalArgumentException("predicate must be an object");
        }
        Map<?, ?> map = (Map<?, ?>) node;
        String op = getString(map, "op");
        if (op == null) {
            throw new IllegalArgumentException("predicate op is required");
        }
        String normalized = normalizeOp(op);

        if ("and".equals(normalized) || "or".equals(normalized) || "not".equals(normalized)) {
            List<?> items = null;
            Object itemsObj = map.get("items");
            if (itemsObj instanceof List) {
                items = (List<?>) itemsObj;
            } else if ("not".equals(normalized)) {
                Object itemObj = map.get("item");
                if (itemObj != null) {
                    List<Object> single = new ArrayList<Object>();
                    single.add(itemObj);
                    items = single;
                }
            }
            if (items == null) {
                throw new IllegalArgumentException("logic items must be an array");
            }
            List<Predicate> predicates = new ArrayList<Predicate>();
            for (Object item : items) {
                predicates.add(parsePredicate(item));
            }
            if ("not".equals(normalized) && predicates.size() != 1) {
                throw new IllegalArgumentException("not requires a single item");
            }
            LogicOp logicOp = "and".equals(normalized) ? LogicOp.AND
                    : "or".equals(normalized) ? LogicOp.OR : LogicOp.NOT;
            return new LogicPredicate(logicOp, predicates);
        }

        if ("exists".equals(normalized) || "not_exists".equals(normalized)) {
            String fromKey = getString(map, "from");
            if (fromKey == null || fromKey.length() == 0) {
                throw new IllegalArgumentException("exists from key is required");
            }
            Object whereObj = map.get("where");
            Predicate where = parsePredicate(whereObj);
            ExistsOp existsOp = "exists".equals(normalized) ? ExistsOp.EXISTS : ExistsOp.NOT_EXISTS;
            return new ExistsPredicate(existsOp, fromKey, where);
        }

        String field = getString(map, "field");
        if (field == null || field.length() == 0) {
            throw new IllegalArgumentException("comparison field is required");
        }
        ComparisonOp comparisonOp = toComparisonOp(normalized);
        Object valueObj = map.get("value");
        ValueExpr valueExpr = toValueExpr(valueObj);
        return new ComparisonPredicate(field, comparisonOp, valueExpr);
    }

    private String getString(Map<?, ?> map, String key) {
        Object value = map.get(key);
        return value == null ? null : String.valueOf(value);
    }

    private String normalizeOp(String op) {
        String normalized = op.trim().toLowerCase().replace('-', '_');
        return normalized.replace(' ', '_');
    }

    private ComparisonOp toComparisonOp(String normalized) {
        if ("eq".equals(normalized) || "=".equals(normalized)) {
            return ComparisonOp.EQ;
        }
        if ("ne".equals(normalized) || "!=".equals(normalized) || "<>".equals(normalized)) {
            return ComparisonOp.NE;
        }
        if ("gt".equals(normalized) || ">".equals(normalized)) {
            return ComparisonOp.GT;
        }
        if ("ge".equals(normalized) || ">=".equals(normalized)) {
            return ComparisonOp.GE;
        }
        if ("lt".equals(normalized) || "<".equals(normalized)) {
            return ComparisonOp.LT;
        }
        if ("le".equals(normalized) || "<=".equals(normalized)) {
            return ComparisonOp.LE;
        }
        if ("in".equals(normalized)) {
            return ComparisonOp.IN;
        }
        if ("not_in".equals(normalized)) {
            return ComparisonOp.NOT_IN;
        }
        if ("like".equals(normalized)) {
            return ComparisonOp.LIKE;
        }
        if ("not_like".equals(normalized)) {
            return ComparisonOp.NOT_LIKE;
        }
        if ("is_null".equals(normalized)) {
            return ComparisonOp.IS_NULL;
        }
        if ("is_not_null".equals(normalized)) {
            return ComparisonOp.IS_NOT_NULL;
        }
        if ("between".equals(normalized)) {
            return ComparisonOp.BETWEEN;
        }
        if ("not_between".equals(normalized)) {
            return ComparisonOp.NOT_BETWEEN;
        }
        throw new IllegalArgumentException("unknown comparison op: " + normalized);
    }

    private ValueExpr toValueExpr(Object valueObj) {
        if (valueObj == null) {
            return new ScalarValue(null, ValueType.NULL);
        }
        if (valueObj instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) valueObj;
            Object ref = map.get("ref");
            if (ref != null) {
                return new FieldRefValue(String.valueOf(ref));
            }
            if (map.containsKey("type") || map.containsKey("value")) {
                return toTypedValue(map);
            }
            throw new IllegalArgumentException("unsupported value object: " + valueObj);
        }
        if (valueObj instanceof List) {
            List<?> list = (List<?>) valueObj;
            List<ScalarValue> items = new ArrayList<ScalarValue>();
            for (Object item : list) {
                items.add(toScalar(item));
            }
            return new ListValue(items);
        }
        return toScalar(valueObj);
    }

    private ValueExpr toTypedValue(Map<?, ?> map) {
        String type = getString(map, "type");
        Object raw = map.get("value");
        if (type == null) {
            return toValueExpr(raw);
        }
        String normalized = normalizeOp(type);
        if ("null".equals(normalized)) {
            return new ScalarValue(null, ValueType.NULL);
        }
        if ("string".equals(normalized)) {
            return ScalarValue.ofString(raw == null ? null : String.valueOf(raw));
        }
        if ("number".equals(normalized)) {
            if (raw instanceof Number) {
                return ScalarValue.ofNumber((Number) raw);
            }
            if (raw == null) {
                return new ScalarValue(null, ValueType.NUMBER);
            }
            return ScalarValue.ofNumber(Double.valueOf(String.valueOf(raw)));
        }
        if ("boolean".equals(normalized)) {
            if (raw instanceof Boolean) {
                return ScalarValue.ofBoolean((Boolean) raw);
            }
            return ScalarValue.ofBoolean(Boolean.valueOf(String.valueOf(raw)));
        }
        if ("list".equals(normalized)) {
            if (!(raw instanceof List)) {
                throw new IllegalArgumentException("list value must be an array");
            }
            List<?> list = (List<?>) raw;
            List<ScalarValue> items = new ArrayList<ScalarValue>();
            for (Object item : list) {
                items.add(toScalar(item));
            }
            return new ListValue(items);
        }
        if ("field_ref".equals(normalized)) {
            if (raw == null) {
                throw new IllegalArgumentException("field_ref value is required");
            }
            return new FieldRefValue(String.valueOf(raw));
        }
        throw new IllegalArgumentException("unknown value type: " + type);
    }

    private ScalarValue toScalar(Object valueObj) {
        if (valueObj == null) {
            return new ScalarValue(null, ValueType.NULL);
        }
        if (valueObj instanceof String) {
            return ScalarValue.ofString((String) valueObj);
        }
        if (valueObj instanceof Number) {
            return ScalarValue.ofNumber((Number) valueObj);
        }
        if (valueObj instanceof Boolean) {
            return ScalarValue.ofBoolean((Boolean) valueObj);
        }
        throw new IllegalArgumentException("unsupported scalar value: " + valueObj);
    }

    private static final class JsonReader {
        private final char[] chars;
        private int pos;

        private JsonReader(String json) {
            this.chars = json.toCharArray();
            this.pos = 0;
        }

        private Object parseValue() {
            skipWhitespace();
            if (pos >= chars.length) {
                throw new IllegalArgumentException("unexpected end of json");
            }
            char ch = chars[pos];
            if (ch == '{') {
                return parseObject();
            }
            if (ch == '[') {
                return parseArray();
            }
            if (ch == '"') {
                return parseString();
            }
            if (ch == 't' || ch == 'f') {
                return parseBoolean();
            }
            if (ch == 'n') {
                return parseNull();
            }
            return parseNumber();
        }

        private Map<String, Object> parseObject() {
            expect('{');
            Map<String, Object> map = new LinkedHashMap<String, Object>();
            skipWhitespace();
            if (peek('}')) {
                pos++;
                return map;
            }
            while (true) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                expect(':');
                Object value = parseValue();
                map.put(key, value);
                skipWhitespace();
                if (peek('}')) {
                    pos++;
                    break;
                }
                expect(',');
            }
            return map;
        }

        private List<Object> parseArray() {
            expect('[');
            List<Object> list = new ArrayList<Object>();
            skipWhitespace();
            if (peek(']')) {
                pos++;
                return list;
            }
            while (true) {
                Object value = parseValue();
                list.add(value);
                skipWhitespace();
                if (peek(']')) {
                    pos++;
                    break;
                }
                expect(',');
            }
            return list;
        }

        private String parseString() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (pos < chars.length) {
                char ch = chars[pos++];
                if (ch == '"') {
                    break;
                }
                if (ch == '\\') {
                    if (pos >= chars.length) {
                        throw new IllegalArgumentException("invalid escape");
                    }
                    char esc = chars[pos++];
                    switch (esc) {
                        case '"':
                        case '\\':
                        case '/':
                            sb.append(esc);
                            break;
                        case 'b':
                            sb.append('\b');
                            break;
                        case 'f':
                            sb.append('\f');
                            break;
                        case 'n':
                            sb.append('\n');
                            break;
                        case 'r':
                            sb.append('\r');
                            break;
                        case 't':
                            sb.append('\t');
                            break;
                        case 'u':
                            sb.append(parseUnicode());
                            break;
                        default:
                            throw new IllegalArgumentException("invalid escape");
                    }
                } else {
                    sb.append(ch);
                }
            }
            return sb.toString();
        }

        private char parseUnicode() {
            if (pos + 4 > chars.length) {
                throw new IllegalArgumentException("invalid unicode escape");
            }
            int code = 0;
            for (int i = 0; i < 4; i++) {
                char ch = chars[pos++];
                code <<= 4;
                if (ch >= '0' && ch <= '9') {
                    code += ch - '0';
                } else if (ch >= 'a' && ch <= 'f') {
                    code += 10 + (ch - 'a');
                } else if (ch >= 'A' && ch <= 'F') {
                    code += 10 + (ch - 'A');
                } else {
                    throw new IllegalArgumentException("invalid unicode escape");
                }
            }
            return (char) code;
        }

        private Boolean parseBoolean() {
            if (match("true")) {
                return Boolean.TRUE;
            }
            if (match("false")) {
                return Boolean.FALSE;
            }
            throw new IllegalArgumentException("invalid boolean");
        }

        private Object parseNull() {
            if (match("null")) {
                return null;
            }
            throw new IllegalArgumentException("invalid null");
        }

        private Number parseNumber() {
            int start = pos;
            if (peek('-')) {
                pos++;
            }
            while (pos < chars.length && isDigit(chars[pos])) {
                pos++;
            }
            boolean isFloat = false;
            if (peek('.')) {
                isFloat = true;
                pos++;
                while (pos < chars.length && isDigit(chars[pos])) {
                    pos++;
                }
            }
            if (peek('e') || peek('E')) {
                isFloat = true;
                pos++;
                if (peek('+') || peek('-')) {
                    pos++;
                }
                while (pos < chars.length && isDigit(chars[pos])) {
                    pos++;
                }
            }
            String token = new String(chars, start, pos - start);
            try {
                if (isFloat) {
                    return Double.valueOf(token);
                }
                return Long.valueOf(token);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("invalid number: " + token);
            }
        }

        private void skipWhitespace() {
            while (pos < chars.length) {
                char ch = chars[pos];
                if (ch == ' ' || ch == '\n' || ch == '\r' || ch == '\t') {
                    pos++;
                } else {
                    break;
                }
            }
        }

        private boolean peek(char ch) {
            return pos < chars.length && chars[pos] == ch;
        }

        private void expect(char ch) {
            if (pos >= chars.length || chars[pos] != ch) {
                throw new IllegalArgumentException("expected '" + ch + "'");
            }
            pos++;
        }

        private boolean match(String token) {
            int len = token.length();
            if (pos + len > chars.length) {
                return false;
            }
            for (int i = 0; i < len; i++) {
                if (chars[pos + i] != token.charAt(i)) {
                    return false;
                }
            }
            pos += len;
            return true;
        }

        private boolean isDigit(char ch) {
            return ch >= '0' && ch <= '9';
        }
    }
}
