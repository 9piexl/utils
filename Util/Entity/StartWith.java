package local.p9x.Util.Entity;

import jakarta.persistence.criteria.Predicate;

public class StartWith implements BasePredicate {
    private final String path;
    private final String prefix;

    public StartWith(String path, String prefix) {
        this.path = path;
        this.prefix = prefix;
    }

    @Override
    public Predicate get(JpaEntityQueryBuilder builder) {
        return builder.startWithPredicate(path, prefix);
    }

    @Override
    public boolean isValue() {
        return prefix != null && !prefix.isEmpty();
    }
}
