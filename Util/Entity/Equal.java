package local.p9x.Util.Entity;

import jakarta.persistence.criteria.Predicate;

import java.io.Serializable;

public class Equal implements BasePredicate {
    String path;
    Object object;
    public Equal(String path, Object object) {
        this.path = path;
        this.object = object;
    }

    public static  Equal of(String path, Object o) {
        return new Equal(path, o);
    }
    public static  Equal of(String path, boolean o) {
        return new Equal(path, Boolean.valueOf(o));
    }

    @Override
    public Predicate get(JpaEntityQueryBuilder builder) {
        if(object instanceof  Boolean){
           return builder.booleanPredicate(path, ((Boolean)object).booleanValue());

        }else{
            return builder.equalPredicate(path,object);
        }

    }

    @Override
    public boolean isValue() {
        return object != null;
    }
}


