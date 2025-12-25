package top.gameoran.predicate_engine.parser;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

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
 * Jackson-based JSON parser for Predicate trees.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * PredicateParser parser = new JacksonPredicateParser();
 * Predicate predicate = parser.parse(json);
 * }</pre>
 */
public class JacksonPredicateParser implements PredicateParser {
    private final ObjectMapper mapper;

    /**
     * Creates a Jackson parser with default ObjectMapper.
     */
    public JacksonPredicateParser() {
        this(new ObjectMapper());
    }

    /**
     * Creates a Jackson parser with custom ObjectMapper.
     *
     * @param mapper object mapper
     */
    public JacksonPredicateParser(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    /**
     * Parses JSON into a Predicate tree.
     * <p>
     * Example:
     * 
     * <pre>{@code
     * Predicate p = parser.parse(json);
     * }</pre>
     *
     * @param input json string
     * @return predicate
     */
    public Predicate parse(String input) {
        if (input == null) {
            throw new IllegalArgumentException("input is required");
        }
        try {
            JsonNode root = mapper.readTree(input);
            return parsePredicate(root);
        } catch (IOException e) {
            throw new IllegalArgumentException("invalid json", e);
        }
    }

    private Predicate parsePredicate(JsonNode node) {
        if (node == null || node.isNull() || !node.isObject()) {
            throw new IllegalArgumentException("predicate must be an object");
        }
        String op = getText(node, "op");
        if (op == null || op.length() == 0) {
            throw new IllegalArgumentException("predicate op is required");
        }
        String normalized = normalizeOp(op);

        if ("and".equals(normalized) || "or".equals(normalized) || "not".equals(normalized)) {
            List<JsonNode> items = getLogicItems(node, normalized);
            List<Predicate> predicates = new ArrayList<Predicate>();
            for (JsonNode item : items) {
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
            String fromKey = getText(node, "from");
            if (fromKey == null || fromKey.length() == 0) {
                throw new IllegalArgumentException("exists from key is required");
            }
            JsonNode whereNode = node.get("where");
            if (whereNode == null || whereNode.isNull()) {
                throw new IllegalArgumentException("where is required");
            }
            Predicate where = parsePredicate(whereNode);
            ExistsOp existsOp = "exists".equals(normalized) ? ExistsOp.EXISTS : ExistsOp.NOT_EXISTS;
            return new ExistsPredicate(existsOp, fromKey, where);
        }

        String field = getText(node, "field");
        if (field == null || field.length() == 0) {
            throw new IllegalArgumentException("comparison field is required");
        }
        ComparisonOp comparisonOp = toComparisonOp(normalized);
        ValueExpr valueExpr = toValueExpr(node.get("value"));
        return new ComparisonPredicate(field, comparisonOp, valueExpr);
    }

    private List<JsonNode> getLogicItems(JsonNode node, String normalized) {
        List<JsonNode> items = new ArrayList<JsonNode>();
        JsonNode itemsNode = node.get("items");
        if (itemsNode != null && itemsNode.isArray()) {
            for (int i = 0; i < itemsNode.size(); i++) {
                items.add(itemsNode.get(i));
            }
            return items;
        }
        if ("not".equals(normalized)) {
            JsonNode itemNode = node.get("item");
            if (itemNode != null && !itemNode.isNull()) {
                items.add(itemNode);
                return items;
            }
        }
        throw new IllegalArgumentException("logic items must be an array");
    }

    private String getText(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            return null;
        }
        return value.asText();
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

    private ValueExpr toValueExpr(JsonNode node) {
        if (node == null || node.isNull()) {
            return new ScalarValue(null, ValueType.NULL);
        }
        if (node.isObject()) {
            JsonNode refNode = node.get("ref");
            if (refNode != null && !refNode.isNull()) {
                return new FieldRefValue(refNode.asText());
            }
            if (node.has("type") || node.has("value")) {
                return toTypedValue(node);
            }
            throw new IllegalArgumentException("unsupported value object: " + node.toString());
        }
        if (node.isArray()) {
            List<ScalarValue> items = new ArrayList<ScalarValue>();
            for (int i = 0; i < node.size(); i++) {
                items.add(toScalar(node.get(i)));
            }
            return new ListValue(items);
        }
        return toScalar(node);
    }

    private ValueExpr toTypedValue(JsonNode node) {
        String type = getText(node, "type");
        JsonNode raw = node.get("value");
        if (type == null || type.length() == 0) {
            return toValueExpr(raw);
        }
        String normalized = normalizeOp(type);
        if ("null".equals(normalized)) {
            return new ScalarValue(null, ValueType.NULL);
        }
        if ("string".equals(normalized)) {
            return ScalarValue.ofString(raw == null || raw.isNull() ? null : raw.asText());
        }
        if ("number".equals(normalized)) {
            if (raw == null || raw.isNull()) {
                return new ScalarValue(null, ValueType.NUMBER);
            }
            if (raw.isInt()) {
                return ScalarValue.ofNumber(Integer.valueOf(raw.asInt()));
            }
            if (raw.isLong()) {
                return ScalarValue.ofNumber(Long.valueOf(raw.asLong()));
            }
            if (raw.isFloat() || raw.isDouble()) {
                return ScalarValue.ofNumber(Double.valueOf(raw.asDouble()));
            }
            return ScalarValue.ofNumber(Double.valueOf(raw.asText()));
        }
        if ("boolean".equals(normalized)) {
            if (raw == null || raw.isNull()) {
                return ScalarValue.ofBoolean(Boolean.FALSE);
            }
            return ScalarValue.ofBoolean(Boolean.valueOf(raw.asText()));
        }
        if ("list".equals(normalized)) {
            if (raw == null || !raw.isArray()) {
                throw new IllegalArgumentException("list value must be an array");
            }
            List<ScalarValue> items = new ArrayList<ScalarValue>();
            for (int i = 0; i < raw.size(); i++) {
                items.add(toScalar(raw.get(i)));
            }
            return new ListValue(items);
        }
        if ("field_ref".equals(normalized)) {
            if (raw == null || raw.isNull()) {
                throw new IllegalArgumentException("field_ref value is required");
            }
            return new FieldRefValue(raw.asText());
        }
        throw new IllegalArgumentException("unknown value type: " + type);
    }

    private ScalarValue toScalar(JsonNode node) {
        if (node == null || node.isNull()) {
            return new ScalarValue(null, ValueType.NULL);
        }
        if (node.isObject() && (node.has("type") || node.has("value"))) {
            ValueExpr expr = toTypedValue(node);
            if (expr instanceof ScalarValue) {
                return (ScalarValue) expr;
            }
            throw new IllegalArgumentException("scalar value must be a scalar");
        }
        if (node.isTextual()) {
            return ScalarValue.ofString(node.asText());
        }
        if (node.isNumber()) {
            if (node.isInt()) {
                return ScalarValue.ofNumber(Integer.valueOf(node.asInt()));
            }
            if (node.isLong()) {
                return ScalarValue.ofNumber(Long.valueOf(node.asLong()));
            }
            if (node.isFloat() || node.isDouble()) {
                return ScalarValue.ofNumber(Double.valueOf(node.asDouble()));
            }
            return ScalarValue.ofNumber(Double.valueOf(node.asText()));
        }
        if (node.isBoolean()) {
            return ScalarValue.ofBoolean(Boolean.valueOf(node.asBoolean()));
        }
        throw new IllegalArgumentException("unsupported scalar value: " + node.toString());
    }
}
