package top.gameoran.predicate_engine.mapping;

import top.gameoran.predicate_engine.predicate.ComparisonOp;

public class LikePatternMapper implements ValueMapper {
    public LikePatternMapper() {
    }

    public Object map(ValueMappingContext context) {
        Object rawValue = context.getRawValue();
        if (rawValue == null) {
            return null;
        }
        ComparisonOp op = context.getOp();
        if (op == ComparisonOp.LIKE || op == ComparisonOp.NOT_LIKE) {
            return "%" + rawValue + "%";
        }
        return rawValue;
    }
}
