package local.p9x.Util.Entity;
import jakarta.persistence.criteria.Predicate;

import java.io.Serializable;

public interface BasePredicate extends Serializable {
    Predicate get(JpaEntityQueryBuilder builder);
    boolean isValue();
}
