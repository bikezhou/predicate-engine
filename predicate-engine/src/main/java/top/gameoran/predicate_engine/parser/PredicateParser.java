package top.gameoran.predicate_engine.parser;

import top.gameoran.predicate_engine.predicate.Predicate;

/**
 * Parses an input string into a Predicate tree.
 * <p>
 * Example:
 * 
 * <pre>{@code
 * PredicateParser parser = new JacksonPredicateParser();
 * Predicate predicate = parser.parse(json);
 * }</pre>
 */
public interface PredicateParser {
    Predicate parse(String input);
}
