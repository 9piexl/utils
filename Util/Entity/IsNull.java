package local.p9x.Util.Entity;

import jakarta.persistence.criteria.Predicate;

public class IsNull implements BasePredicate {
    private final String path;

    public IsNull(String path) {
        this.path = path;
    }
    public static IsNull  of (String path) {
        return new IsNull(path);
    }

    @Override
    public Predicate get(JpaEntityQueryBuilder builder) {
        return builder.isNullPredicate(path);
    }

    @Override
    public boolean isValue() {
        return true; // isNull 條件總是有效
    }
}
