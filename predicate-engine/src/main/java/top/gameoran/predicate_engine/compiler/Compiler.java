package top.gameoran.predicate_engine.compiler;

import top.gameoran.predicate_engine.predicate.Predicate;

public interface Compiler<R> {
    R compile(Predicate predicate);
}
