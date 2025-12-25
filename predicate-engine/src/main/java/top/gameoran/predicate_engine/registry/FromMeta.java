package top.gameoran.predicate_engine.registry;

public class FromMeta {
    private final String key;
    private final String from;

    public FromMeta(String key, String from) {
        this.key = key;
        this.from = from;
    }

    public String getKey() {
        return key;
    }

    public String getFrom() {
        return from;
    }
}
