# Predicate Engine 使用说明

本文档介绍如何构建查询条件（Predicate）、编译 SQL，以及 JSON 条件解析的使用方式。示例基于当前代码结构与接口定义。

## 目录

- 快速开始
- 核心概念
- 构建 Predicate 示例
- SQL 编译器（QuerySqlCompiler）
- BindContext（JDBC / MyBatis）
- ValueMapper（值映射）
- JSON 条件解析（JsonPredicateParser）
- FromRegistry（EXISTS 白名单）

## 快速开始

1. 准备字段注册表（FieldRegistry）
2. 构建 Predicate
3. 选择 BindContext
4. 使用 QuerySqlCompiler 编译为 SQL + 参数

```java
FieldRegistry registry = buildRegistry();
BindContext bindContext = new JdbcBindContext();
CompileContext ctx = new CompileContext(bindContext);
QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, registry);

Predicate predicate = new ComparisonPredicate("age", ComparisonOp.GT, ScalarValue.ofNumber(18));
CompiledQuery query = compiler.compile(predicate);
System.out.println(query.getSql());    // t.age > ?
System.out.println(query.getParams()); // [18]
```

## 核心概念

### Predicate 体系

- `Predicate`：条件表达式接口
- `ComparisonPredicate`：比较条件
- `LogicPredicate`：逻辑组合（AND/OR/NOT）
- `ExistsPredicate`：EXISTS/NOT EXISTS 子查询

### 值表达式

- `ScalarValue`：标量
- `ListValue`：列表值（用于 IN/BETWEEN 等）
- `FieldRefValue`：字段引用

### 编译结果

- `CompiledQuery`：包含 `sql` 与 `params`

## 构建 Predicate 示例

### 1) 基本比较

```java
Predicate p = new ComparisonPredicate(
    "age", ComparisonOp.GE, ScalarValue.ofNumber(18)
);
```

### 2) IN/NOT IN

```java
List<ScalarValue> items = new ArrayList<ScalarValue>();
items.add(ScalarValue.ofNumber(10));
items.add(ScalarValue.ofNumber(20));

Predicate p = new ComparisonPredicate(
    "score", ComparisonOp.IN, new ListValue(items)
);
```

### 3) BETWEEN/NOT BETWEEN

```java
List<ScalarValue> range = new ArrayList<ScalarValue>();
range.add(ScalarValue.ofNumber(100));
range.add(ScalarValue.ofNumber(200));

Predicate p = new ComparisonPredicate(
    "salary", ComparisonOp.BETWEEN, new ListValue(range)
);
```

### 4) 逻辑组合

```java
List<Predicate> items = new ArrayList<Predicate>();
items.add(new ComparisonPredicate("age", ComparisonOp.GT, ScalarValue.ofNumber(18)));
items.add(new ComparisonPredicate("status", ComparisonOp.EQ, ScalarValue.ofString("enabled")));

Predicate p = new LogicPredicate(LogicOp.AND, items);
```

### 5) EXISTS

```java
List<Predicate> whereItems = new ArrayList<Predicate>();
whereItems.add(new ComparisonPredicate("user_id", ComparisonOp.EQ, new FieldRefValue("id_ref")));
whereItems.add(new ComparisonPredicate("age", ComparisonOp.GT, ScalarValue.ofNumber(30)));

Predicate where = new LogicPredicate(LogicOp.AND, whereItems);
Predicate p = new ExistsPredicate(ExistsOp.EXISTS, "orders", where);
```

## SQL 编译器（QuerySqlCompiler）

```java
BindContext bindContext = new JdbcBindContext();
CompileContext ctx = new CompileContext(bindContext);
QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, registry);
CompiledQuery query = compiler.compile(predicate);
```

说明：

- `compile` 会在每次调用时清空 BindContext 的参数缓存。
- 如果值为 `FieldRefValue`，编译为字段对字段比较。
- IN/NOT IN/BETWEEN 需要 `ListValue`。

## BindContext（JDBC / MyBatis）

### JDBC

```java
BindContext bindContext = new JdbcBindContext();
```

输出占位符为 `?`。

### MyBatis

```java
BindContext bindContext = new MyBatisBindContext("p");
```

输出占位符为 `#{p1}`、`#{p2}`...  
不传前缀时默认 `param`。

## ValueMapper（值映射）

通过 `FieldMeta` 配置值映射逻辑，例如：

```java
Map<String, Object> dict = new HashMap<String, Object>();
dict.put("enabled", 1);
dict.put("disabled", 0);

ValueMapper mapper = new DictValueMapper(dict);
FieldMeta status = new FieldMeta("status", "t.status", mapper);
```

说明：

- `DictValueMapper` 默认严格模式，未命中字典会抛错。
- 如需回退原值，可使用 `new DictValueMapper(dict, false)`。

LIKE 映射：

```java
FieldMeta name = new FieldMeta("name", "t.name", new LikePatternMapper(LikePatternMapper.Mode.CONTAINS));
```

说明：

- `LikePatternMapper` 支持 `CONTAINS` / `STARTS_WITH` / `ENDS_WITH` / `RAW` 四种模式。
- 默认构造使用 `CONTAINS`，等价于 `%value%`。

## JSON 条件解析（JsonPredicateParser）

### 基础格式

```json
{ "op": "and", "items": [{ "field": "name", "op": "like", "value": "abc" }] }
```

### 字段引用

```json
{ "field": "user_id", "op": "eq", "value": { "ref": "id_ref" } }
```

### NOT 单项

```json
{ "op": "not", "item": { "field": "deleted", "op": "eq", "value": true } }
```

### 类型声明

```json
{ "field": "age", "op": ">", "value": { "type": "number", "value": 30 } }
```

### 多层 EXISTS

```json
{
  "op": "exists",
  "from": "orders",
  "where": {
    "op": "and",
    "items": [
      { "field": "user_id", "op": "eq", "value": { "ref": "id_ref" } },
      {
        "op": "exists",
        "from": "payments",
        "where": {
          "op": "and",
          "items": [
            {
              "field": "pay_user_id",
              "op": "eq",
              "value": { "ref": "id_ref" }
            },
            {
              "field": "amount",
              "op": "between",
              "value": { "type": "list", "value": [100, 500] }
            }
          ]
        }
      }
    ]
  }
}
```

### 解析与编译

```java
FromRegistry fromRegistry = buildFromRegistry();
JsonPredicateParser parser = new JsonPredicateParser();
Predicate predicate = parser.parse(json);

BindContext bindContext = new JdbcBindContext();
CompileContext ctx = new CompileContext(bindContext);
QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, registry, fromRegistry);
CompiledQuery query = compiler.compile(predicate);
```

## PredicateParser 接口与 Jackson 解析器

- `PredicateParser` 是统一解析入口接口。
- `JsonPredicateParser` 使用内置轻量解析器，只保留 `fromKey`，并在编译期映射。
- `JacksonPredicateParser` 使用 Jackson，高性能解析 JSON，同样只保留 `fromKey`。

示例：

```java
PredicateParser parser = new JacksonPredicateParser();
Predicate predicate = parser.parse(json);
QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, registry, fromRegistry);
CompiledQuery query = compiler.compile(predicate);
```

## FromRegistry（EXISTS 白名单）

推荐通过 `FromRegistry` 管理 `from` 来源，避免前端直接控制表名与别名。

```java
Map<String, FromMeta> fromMap = new HashMap<String, FromMeta>();
fromMap.put("orders", new FromMeta("orders", "orders o"));
fromMap.put("payments", new FromMeta("payments", "payments p"));
FromRegistry fromRegistry = new WhiteListFromRegistry(fromMap);
```

在 JSON 中仅传 `from` key，例如 `"from":"orders"`，由编译器映射为 `orders o`。

如果需要在编译阶段启用白名单解析，可以使用：

```java
QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, registry, fromRegistry);
```

如果确实需要直接拼接 `from`（不推荐），可使用：

```java
QuerySqlCompiler compiler = new QuerySqlCompiler(ctx, registry, null, true);
```
