package top.gameoran.predicate_engine.parser;

import top.gameoran.predicate_engine.predicate.Predicate;

public interface PredicateParser {
    Predicate parse(String input);
}
