package local.p9x.Util.Entity;


import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.metamodel.PluralAttribute;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IteratorUtils;
import org.apache.commons.lang3.StringUtils;
//import org.hibernate.query.criteria.internal.path.PluralAttributePath;

import org.hibernate.query.sqm.tree.domain.SqmEntityValuedSimplePath;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.support.PageableExecutionUtils;

import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;


//https://gist.github.com/ufuk/2ca63e392cc61d5b5277249dc23d4eca
public class JpaEntityQueryBuilder<E> {

    private final EntityManager entityManager;

    private final Class<E> entityClass;

    private final CriteriaBuilder criteriaBuilder;

    private final CriteriaQuery<E> criteriaQuery;

    private final Root<E> root;

    private final List<Predicate> predicates = new ArrayList<>();

    private final List<Order> orders = new ArrayList<>();

    private final Map<String, Join<?, ?>> joins = new HashMap<>();

    private Integer firstResult;

    private Integer maxResults;

    private EntityGraph<E> entityGraph;
    private Class<?> resultClass;
    private Boolean distinct = null;
    private JoinType joinType = JoinType.LEFT;

    private JpaEntityQueryBuilder(EntityManager entityManager, Class<E> entityClass) {
        this.entityManager = entityManager;
        this.entityClass = entityClass;
        this.criteriaBuilder = entityManager.getCriteriaBuilder();
        this.criteriaQuery = criteriaBuilder.createQuery(entityClass);
        this.root = criteriaQuery.from(criteriaQuery.getResultType());
    }

    private JpaEntityQueryBuilder(EntityManager entityManager, Class<?> resultClass, Class<E> entityClass) {
        this.entityManager = entityManager;
        this.entityClass = entityClass;
        this.criteriaBuilder = entityManager.getCriteriaBuilder();
        this.criteriaQuery = (CriteriaQuery<E>) criteriaBuilder.createQuery(resultClass);
        this.root = criteriaQuery.from(entityClass);
    }

    public static <T> JpaEntityQueryBuilder<T> initialize(EntityManager entityManager, Class<T> entityClass) {
        return new JpaEntityQueryBuilder<>(entityManager, entityClass);
    }

    public static <T> JpaEntityQueryBuilder<T> select(EntityManager entityManager, Class<T> entityClass) {
        return new JpaEntityQueryBuilder<>(entityManager, entityClass);
    }

    public static <T> JpaEntityQueryBuilder<?> select(EntityManager entityManager, Class<?> resultClass, Class<T> entityClass) {
        return new JpaEntityQueryBuilder<>(entityManager, resultClass, entityClass);
    }

    public static <T> JpaEntityQueryBuilder<Long> countSelect(EntityManager entityManager, Class<T> entityClass) {
        return new JpaEntityQueryBuilder<>(entityManager, entityClass, Long.class);
    }

    public List<E> list(long first, long count) {
        this.firstResult = Math.toIntExact(first);
        this.maxResults = Math.toIntExact(count);
        return list();
    }

    public List<E> list(Integer first, Integer count) {
        this.firstResult = first;
        this.maxResults = count;
        return list();
    }

    public List<E> list(String path) {
        TypedQuery<E> typedQuery = prepareSelectTypedQuery(path);
        if (firstResult != null) {
            typedQuery.setFirstResult(firstResult);
        }
        if (maxResults != null) {
            typedQuery.setMaxResults(maxResults);
        }
        if (entityGraph != null) {
            typedQuery.setHint("jakarta.persistence.loadgraph", entityGraph);
        }
        return typedQuery.getResultList();
    }

    public List<E> list(String... path) {
        TypedQuery<E> typedQuery = prepareSelectTypedQuery(path);
        if (firstResult != null) {
            typedQuery.setFirstResult(firstResult);
        }
        if (maxResults != null) {
            typedQuery.setMaxResults(maxResults);
        }
        if (entityGraph != null) {
            typedQuery.setHint("jakarta.persistence.loadgraph", entityGraph);
        }
        return typedQuery.getResultList();
    }

    /**
     * Executes the query and returns the result list.
     * This method applies pagination (firstResult, maxResults) and entity graphs if they have been set on the builder.
     *
     * @return A list of entities of type E.
     */
    public List<E> list() {

        TypedQuery<E> typedQuery = prepareSelectTypedQuery();
        if (firstResult != null) {
            typedQuery.setFirstResult(firstResult);
        }
        if (maxResults != null) {
            typedQuery.setMaxResults(maxResults);
        }
        if (entityGraph != null) {
            typedQuery.setHint("jakarta.persistence.loadgraph", entityGraph);
        }
        return typedQuery.getResultList();

    }

    public E singleSResult() {
        TypedQuery<E> typedQuery = prepareSelectTypedQuery();
        if (entityGraph != null) {
            typedQuery.setHint("jakarta.persistence.loadgraph", entityGraph);
        }
        return typedQuery.getSingleResult();
    }
    public E singleSResult(String path) {
        TypedQuery<E> typedQuery = prepareSelectTypedQuery(path);
        if (entityGraph != null) {
            typedQuery.setHint("jakarta.persistence.loadgraph", entityGraph);
        }
        return typedQuery.getSingleResult();
    }

    public Page<E> page(PageRequest pageRequest) {
        this.firstResult = Long.valueOf(pageRequest.getOffset()).intValue();
        this.maxResults = pageRequest.getPageSize();

        IteratorUtils.toList(pageRequest.getSort().iterator())
                .forEach(sort -> addOrderBy(sort.getProperty(), sort.isAscending()));

        return PageableExecutionUtils.getPage(list(), pageRequest, this::count);
    }


    public long count() {  //for pageable version
        if (root.getJavaType().getName().equals(criteriaQuery.getResultType().getName())) {
            CriteriaQuery<Long> countCriteriaQuery = criteriaBuilder.createQuery(Long.class);
            final Root<E> root = countCriteriaQuery.from(entityClass);
            joins.forEach((key, value) -> root.join(key));
            countCriteriaQuery.select(criteriaBuilder.count(root)).distinct(true);
            countCriteriaQuery.where(predicates.toArray(new Predicate[]{}));
            TypedQuery<Long> typedQuery = entityManager.createQuery(countCriteriaQuery);
            return typedQuery.getSingleResult();
        } else {
            joins.forEach((key, value) -> root.join(key));
            this.criteriaQuery.select((Selection<? extends E>) criteriaBuilder.count(root)).distinct(true);
            this.criteriaQuery.where(predicates.toArray(new Predicate[]{}));
            TypedQuery<Long> typedQuery = (TypedQuery<Long>) entityManager.createQuery(criteriaQuery);
            return typedQuery.getSingleResult();
        }


    }


    private TypedQuery<E> prepareSelectTypedQuery() {
        if (distinct != null) {
            criteriaQuery.select(root).distinct(distinct);
        }
        criteriaQuery.where(predicates.toArray(new Predicate[]{})).orderBy(orders);
        return entityManager.createQuery(criteriaQuery);
    }

    private TypedQuery<E> prepareSelectTypedQuery(String path) {
        if (distinct != null) {
            criteriaQuery.select(root.get(path)).distinct(distinct);
        } else {
            criteriaQuery.select(root.get(path));
        }
        criteriaQuery.where(predicates.toArray(new Predicate[]{})).orderBy(orders);
        return entityManager.createQuery(criteriaQuery);
    }

    private TypedQuery<E> prepareSelectTypedQuery(String... path) {
        if (path.length == 1) {
            return prepareSelectTypedQuery(path[0]);
        } else {
            List<Selection<?>> selectionList = new ArrayList<>();
            for (String string : path) {
                selectionList.add(root.get(string));
            }
            criteriaQuery.multiselect(selectionList);
        }

        criteriaQuery.where(predicates.toArray(new Predicate[]{})).orderBy(orders);
        return entityManager.createQuery(criteriaQuery);
    }

    public <J> JpaEntityQueryBuilder<E> innerJoin(String attribute) {
        joins.put(attribute, root.join(attribute, JoinType.INNER));
        return this;
    }

    public <J> JpaEntityQueryBuilder<E> leftJoin(String attribute) {
        joins.put(attribute, root.join(attribute, JoinType.LEFT));
        return this;
    }

    //    public JpaEntityQueryBuilder<E> innerFetch(String attribute) {
    public JpaEntityQueryBuilder<E> leftJoinFetch(String attribute) {
        root.fetch(attribute, JoinType.LEFT);
        return this;
    }


    public JpaEntityQueryBuilder<E> addOrderBy(String path, boolean ascending) {
        if (ascending) {
            addAscendingOrderBy(path);
        } else {
            addDescendingOrderBy(path);
        }
        return this;
    }

    public JpaEntityQueryBuilder<E> orderByASC(String path) {

        return orderBy(path, true);
    }

    public JpaEntityQueryBuilder<E> orderByDESC(String path) {
        return orderBy(path, false);
    }

    public JpaEntityQueryBuilder<E> orderBy(String path, boolean ascending) {
        if (StringUtils.isNotEmpty(path)) {
            if (ascending) {
                addAscendingOrderBy(path);
            } else {
                addDescendingOrderBy(path);
            }
        }
        return this;
    }


    /**
     * Adds an order by clause for the specified path.
     *
     * @param path        The path to the attribute to order by
     * @param defaultPath The path to the attribute to order by  when path is empty or Null
     * @param ascending   True for ascending order, false for descending
     * @return This JpaEntityQueryBuilder instance for method chaining
     */
    public JpaEntityQueryBuilder<E> orderBy(String path, String defaultPath, boolean ascending) {
        if (StringUtils.isNotEmpty(path)) {
            if (ascending) {
                addAscendingOrderBy(path);
            } else {
                addDescendingOrderBy(path);
            }
        } else {
            if (ascending) {
                addAscendingOrderBy(defaultPath);
            } else {
                addDescendingOrderBy(defaultPath);
            }
        }
        return this;
    }


    public JpaEntityQueryBuilder<E> addAscendingOrderBy(String path) {
        orders.add(criteriaBuilder.asc(toJpaPath(path)));
        return this;
    }

    public JpaEntityQueryBuilder<E> addDescendingOrderBy(String path) {
        orders.add(criteriaBuilder.desc(toJpaPath(path)));
        return this;
    }

    public JpaEntityQueryBuilder<E> setFirstResult(Long firstResult) {
        this.firstResult = Math.toIntExact(firstResult);
        return this;
    }

    public JpaEntityQueryBuilder<E> setMaxResults(Long maxResults) {
        this.maxResults = Math.toIntExact(maxResults);
        return this;
    }

    public JpaEntityQueryBuilder<E> setFirstResult(Integer firstResult) {
        this.firstResult = firstResult;
        return this;
    }

    public JpaEntityQueryBuilder<E> setMaxResults(Integer maxResults) {
        this.maxResults = maxResults;
        return this;
    }

    public JpaEntityQueryBuilder<E> objectEqualsTo(String path, Object value) {
        if (value != null) {
            addEqualPredicate(path, value);
        }
        return this;
    }

    public JpaEntityQueryBuilder<E> notEqual(String path, Object value) {
        if (value != null) {
            addNotEqualPredicate(path, value);
        }
        return this;
    }

    public JpaEntityQueryBuilder<E> andEqualsTo(String path, Object value) {
        return objectEqualsTo(path, value);
    }

    public JpaEntityQueryBuilder<E> isEqual(String path, Object value) {
        return objectEqualsTo(path, value);
    }

    public JpaEntityQueryBuilder<E> where() {
        return this;
    }


    public Optional<Predicate> objectEqualsToPredicate(String path, Object value) {
        if (value != null) {
            return Optional.of(equalPredicate(path, value));
        }
        return Optional.empty();
    }

    public JpaEntityQueryBuilder<E> like(String path, String value) {
        if (StringUtils.isNotBlank(value)) {
            predicates.add(criteriaBuilder.like(toJpaPath(path), '%' + value + '%'));
        }
        return this;
    }

    public JpaEntityQueryBuilder<E> likeCaseInsensitive(String path, String value) {
        if (StringUtils.isNotBlank(value)) {
            predicates.add(criteriaBuilder.like(criteriaBuilder.lower(toJpaPath(path)), '%' + value.toLowerCase() + '%'));
        }
        return this;
    }

    public JpaEntityQueryBuilder<E> addInDisjunction(Optional<Predicate>... optionalPredicates) {
        List<Predicate> predicateList = Arrays.stream(optionalPredicates).filter(Optional::isPresent).map(Optional::get).collect(Collectors.toList());
        if (predicateList.size() > 1) {
            predicates.add(criteriaBuilder.or(predicateList.toArray(new Predicate[]{})));
        } else if (predicateList.size() == 1) {
            predicates.add(predicateList.get(0));
        }
        return this;
    }

    /// this is user or  not and
    public JpaEntityQueryBuilder<E> objectEqualsToMultiPathInDisjunction(Object value, String... paths) {
        if (Objects.nonNull(value) && paths.length != 0) {
            if (paths.length > 1) {
                predicates.add(criteriaBuilder.or(Arrays.stream(paths).map(path -> equalPredicate(path, value)).collect(Collectors.toList()).toArray(new Predicate[]{})));
            } else {
                objectEqualsTo(paths[0], value);
            }
        }
        return this;
    }

    public JpaEntityQueryBuilder<E> stringEqualsToMultiPathInDisjunction(String value, String... paths) {
        if (StringUtils.isNotBlank(value) && paths.length != 0) {
            if (paths.length > 1) {
                predicates.add(criteriaBuilder.or(Arrays.stream(paths).map(path -> equalPredicate(path, value)).collect(Collectors.toList()).toArray(new Predicate[]{})));
            } else {
                stringEqualsTo(paths[0], value);
            }
        }
        return this;
    }

    public JpaEntityQueryBuilder<E> orEquals(String path, Object... objects) {
        if (StringUtils.isNotBlank(path) && objects.length != 0) {
            if (objects.length > 1) {
                predicates.add(criteriaBuilder.or(Arrays.stream(objects)
                        .map(obj -> this.equalPredicate(path, obj))
                        .toList().toArray(new Predicate[]{})));
            } else {
                this.equalPredicate(path, objects[0]);
            }
        }
        return this;
    }


    public JpaEntityQueryBuilder<E> likeMulti(String value, String... paths) {
        if (StringUtils.isNotBlank(value) && paths.length != 0) {
            value = '%' + value + '%';
            if (paths.length > 1) {
                String finalValue = value;
                predicates.add(criteriaBuilder.or(Arrays.stream(paths).map(path -> likeCaseInsensitivePredicate(path, finalValue)).toList().toArray(new Predicate[]{})));
            } else {
                this.predicates.add(likeCaseInsensitivePredicate(paths[0], value));
            }
        }
        return this;
    }


    public JpaEntityQueryBuilder<E> addOr(Optional<EqualPredicate>... optionalPredicates) {
        List<Predicate> predicateList = Arrays.stream(optionalPredicates).filter(Optional::isPresent).map(x -> x.get().get().get()).collect(Collectors.toList());
        if (predicateList.size() > 1) {
            predicates.add(criteriaBuilder.or(predicateList.toArray(new Predicate[]{})));
        } else if (predicateList.size() == 1) {
            predicates.add(predicateList.get(0));
        }
        return this;
    }


    public JpaEntityQueryBuilder<E> Or(BasePredicate... basePredicates) {
        List<Predicate> predicateList = Arrays.stream(basePredicates)
                .filter(BasePredicate::isValue)
                .map(x -> x.get(JpaEntityQueryBuilder.this))
                .toList();
        if (predicateList.size() > 1) {
            predicates.add(criteriaBuilder.or(predicateList.toArray(new Predicate[]{})));
        } else if (predicateList.size() == 1) {
            predicates.add(predicateList.get(0));
        }
        return this;
    }


    public JpaEntityQueryBuilder<E> stringEqualsTo(String path, String value) {
        if (StringUtils.isNotBlank(value)) {
            addEqualPredicate(path, value);
        }
        return this;
    }

    public JpaEntityQueryBuilder<E> greaterThanOrEqualsTo(String path, Comparable comparable) {
        if (Objects.nonNull(comparable)) {
            predicates.add(criteriaBuilder.greaterThanOrEqualTo(toJpaPath(path), comparable));
        }
        return this;
    }


    public JpaEntityQueryBuilder<E> lessThanOrEqualsTo(String path, Comparable comparable) {
        if (Objects.nonNull(comparable)) {
            predicates.add(criteriaBuilder.lessThanOrEqualTo(toJpaPath(path), comparable));
        }
        return this;
    }

    /*    public JpaEntityQueryBuilder<E> between(String path, Date firstDate, Date secondDate) {
            if (Objects.nonNull(firstDate) && Objects.nonNull(secondDate)) {
                predicates.add(criteriaBuilder.between(toJpaPath(path), firstDate, secondDate));
            }
            return this;
        }*/
    //between including Date, Calendar, Number (like Integer, Long, Double), and String.
    public JpaEntityQueryBuilder<E> between(String path, Comparable minValue, Comparable maxValue) {
        if (Objects.nonNull(minValue) && Objects.nonNull(maxValue)) {
            predicates.add(criteriaBuilder.between(toJpaPath(path), minValue, maxValue));
        }
        return this;
    }


    /**
     * Adds a predicate to check if a value is in a collection for the specified path.
     *
     * @param path       The path to the Entity  of  attribute to check
     * @param collection The collection of values to check against
     * @return This JpaEntityQueryBuilder instance for method chaining
     */
    public JpaEntityQueryBuilder<E> in(String path, Collection<?> collection) {
        if (CollectionUtils.isNotEmpty(collection)) {
            predicates.add(criteriaBuilder.in(toJpaPath(path)).value(collection));
        }
        return this;
    }

    /**
     * Adds a predicate to check if a value is null for the specified path.
     *
     * @param path   The path to the Entity  of  attribute to check
     * @param object To Check The Object value is in the Member of the  Entity 's attribute(Collection  Field)
     * @return This JpaEntityQueryBuilder instance for method chaining
     */
    public JpaEntityQueryBuilder<E> in(String path, Object object) {
        if (Objects.nonNull(object)) {
            predicates.add(criteriaBuilder.isMember(object, toJpaPath(path)));
        }
        return this;
    }


    public JpaEntityQueryBuilder<E> isNull(String path) {
        predicates.add(criteriaBuilder.isNull(toJpaPath(path)));
        return this;
    }

    public JpaEntityQueryBuilder<E> isNotNull(String path) {
        predicates.add(criteriaBuilder.isNotNull(toJpaPath(path)));
        return this;
    }

    public JpaEntityQueryBuilder<E> isTrue(String path) {
        predicates.add(criteriaBuilder.isTrue(toJpaPath(path)));
        return this;
    }

    public JpaEntityQueryBuilder<E> isFalse(String path) {
        predicates.add(criteriaBuilder.isFalse(toJpaPath(path)));
        return this;
    }

    public JpaEntityQueryBuilder<E> isNullOrFalse(String path) {
        predicates.add(criteriaBuilder.or(criteriaBuilder.isNull(toJpaPath(path))
                , criteriaBuilder.isFalse(toJpaPath(path))));
        return this;
    }

    public JpaEntityQueryBuilder<E> isNullOrTrue(String path) {
        predicates.add(criteriaBuilder.or(criteriaBuilder.isNull(toJpaPath(path))
                , criteriaBuilder.isTrue(toJpaPath(path))));
        return this;
    }


    private void addEqualPredicate(String path, Object value) {
        predicates.add(equalPredicate(path, value));
    }

    private void addNotEqualPredicate(String path, Object value) {
        predicates.add(notEqualPredicate(path, value));
    }

    protected Predicate equalPredicate(String path, Object value) {
        return criteriaBuilder.equal(toJpaPath(path), value);
    }
    protected Predicate booleanPredicate(String path, Boolean value) {
        if(value){
            return criteriaBuilder.isTrue(toJpaPath(path));
        }else{
            return criteriaBuilder.isFalse(toJpaPath(path));
        }

    }

    protected Predicate notEqualPredicate(String path, Object value) {
        return criteriaBuilder.notEqual(toJpaPath(path), value);
    }

    protected Predicate likePredicate(String path, String value) {
        return criteriaBuilder.like(toJpaPath(path), '%' + value + '%');
    }

    protected Predicate startWithPredicate(String path, String value) {
        return criteriaBuilder.like(toJpaPath(path), '%' + value);
    }

    protected Predicate endWithPredicate(String path, String value) {
        return criteriaBuilder.like(toJpaPath(path), value + '%');
    }

    protected Predicate isNullPredicate(String path) {
        return criteriaBuilder.isNull(toJpaPath(path));
    }


    private Predicate likeCaseInsensitivePredicate(String path, String value) {
        return criteriaBuilder.like(criteriaBuilder.lower(toJpaPath(path)), '%' + value.toLowerCase() + '%');
    }


    private <T> Path<T> toJpaPath(String stringPath) {
        String[] pathParts = StringUtils.split(stringPath, '.');

        assert pathParts != null && pathParts.length > 0 : "Path cannot be empty";

        Path<?> jpaPath = root;
        if (pathParts.length == 1) {
            if (jpaPath.get(stringPath) instanceof PluralAttribute) {
                // Handle plural attributes (collections, maps, etc.)
                if (joins.containsKey(stringPath)) {
                    jpaPath = joins.get(stringPath);
                } else {
                    Join<?, ?> join = ((From<?, ?>) jpaPath).join(stringPath); //default
                    // Join<?, ?> join = ((From<?, ?>) jpaPath).join(eachPathPart,JoinType.LEFT);
                    joins.put(stringPath, join);
                    jpaPath = join;
                }
            } else if (jpaPath.get(stringPath) instanceof SqmEntityValuedSimplePath) {
                if (!joins.containsKey(stringPath)) {
                    Join<?, ?> join = ((Root<?>) jpaPath).join(stringPath, joinType);
                    joins.put(stringPath, join);
                    jpaPath = join;
                }else{
                    jpaPath.get(stringPath);
                }
            } else {
                jpaPath = jpaPath.get(stringPath);
            }
        } else {

            for (int i = 0; i < pathParts.length; i++) {
                String part = pathParts[i];
                boolean isLast = (i == pathParts.length - 1);
                if (jpaPath instanceof Root) {
                    // First step: join from root
                    if (isLast) {
                        jpaPath = ((Root<?>) jpaPath).get(part);
                    } else {
                        if (!joins.containsKey(part)) {
                            Join<?, ?> join = ((From<?, ?>) jpaPath).join(part, joinType);
                            joins.put(part, join);
                            jpaPath = join;
                        } else {
                            jpaPath = joins.get(part);
                        }
                    }
                } else if (jpaPath instanceof From) {
                    // Subsequent steps: join from previous join
                    if (isLast) {
                        jpaPath = ((From<?, ?>) jpaPath).get(part);
                    } else {
                        if (!joins.containsKey(part)) {
                            Join<?, ?> join = ((From<?, ?>) jpaPath).join(part, joinType);
                            joins.put(stringPath, join);
                            jpaPath = join;
                        } else {
                            jpaPath = joins.get(part);
                        }
                    }
                } else {
                    // If it's already a scalar path, just navigate
                    jpaPath = jpaPath.get(part);
                }
            }


        }

        /*
        for (int i = 0; i < pathParts.length; i++) {
            String eachPathPart = pathParts[i];
            // PluralAttribute 代表集合型別的屬性（例如 List、Set、Map）。
            if (jpaPath instanceof PluralAttribute) {
                // Handle plural attributes (collections, maps, etc.)
                if (joins.containsKey(eachPathPart)) {
                    jpaPath = joins.get(eachPathPart);
                } else {
                    Join<?, ?> join = ((From<?, ?>) jpaPath).join(eachPathPart); //default
                    // Join<?, ?> join = ((From<?, ?>) jpaPath).join(eachPathPart,JoinType.LEFT);
                    joins.put(eachPathPart, join);
                    jpaPath = join;
                }
            }else if (i > 0 && jpaPath instanceof SqmEntityValuedSimplePath) {
                if (joins.containsKey(eachPathPart)) {
                    jpaPath = joins.get(eachPathPart);
                } else {
                    Join<?, ?> join = ((From<?, ?>) jpaPath).join(eachPathPart, joinType); //default
                    joins.put(eachPathPart, join);
                    jpaPath = join;
                }
            } else {
                // Handle singular attributes
                jpaPath = jpaPath.get(eachPathPart);
            }
        }*/
      /*  for (String eachPathPart : pathParts) {  //PluralAttribute 代表集合型別的屬性（例如 List、Set、Map）。
            if (jpaPath instanceof PluralAttribute) {
                // Handle plural attributes (collections, maps, etc.)
                if (joins.containsKey(eachPathPart)) {
                    jpaPath = joins.get(eachPathPart);
                } else {
                    Join<?, ?> join = ((From<?, ?>) jpaPath).join(eachPathPart,JoinType.INNER);//default
                   // Join<?, ?> join = ((From<?, ?>) jpaPath).join(eachPathPart,joinType);
                    joins.put(eachPathPart, join);
                    jpaPath = join;
                }
            } else {
                // Handle singular attributes

                jpaPath = jpaPath.get(eachPathPart);
            }
        }*/

        return (Path<T>) jpaPath;
    }

    /*
    Hibernet 5 version
    private <T> Path<T> toJpaPath(String stringPath) {
        String[] pathParts = StringUtils.split(stringPath, '.');

        assert pathParts != null && pathParts.length > 0 : "Path cannot be empty";

        Path<T> jpaPath = null;
        for (String eachPathPart : pathParts) {
            if (jpaPath == null) {
                jpaPath = root.get(eachPathPart);
            } else if (jpaPath instanceof PluralAttributePath && joins.containsKey(((PluralAttributePath<?>) jpaPath).getAttribute().getName())) {
                jpaPath = joins.get(((PluralAttributePath<?>) jpaPath).getAttribute().getName()).get(eachPathPart);
            } else {
                jpaPath = jpaPath.get(eachPathPart);
            }
        }

        return jpaPath;
    }*/

    /**
     * Sets the entity graph for the query.
     *
     * @param attributePaths the attribute paths to include in the entity graph
     * @return the query builder
     */
    public JpaEntityQueryBuilder<E> setEntityGraph(String... attributePaths) {
        entityGraph = entityManager.createEntityGraph(entityClass);
        EntityGraphUtil.createEntityGraphWithPatterns(entityGraph, attributePaths);
        return this;
    }

    public JpaEntityQueryBuilder<E> distinct(boolean distinct) {
        this.distinct = distinct;
        return this;
    }

    public JpaEntityQueryBuilder<E> groupBy(String... paths) {
        criteriaQuery.groupBy(Arrays.stream(paths).map(this::toJpaPath).toArray(Path[]::new));
        return this;
    }

    public JpaEntityQueryBuilder<E> havingGreaterThan(String path, int count) {
        criteriaQuery.having(criteriaBuilder.greaterThan(criteriaBuilder.count(toJpaPath(path)), (long) count));
        return this;
    }

    public JpaEntityQueryBuilder<E> havingGreaterThanOrEqualTo(String path, int count) {
        criteriaQuery.having(criteriaBuilder.greaterThanOrEqualTo(criteriaBuilder.count(toJpaPath(path)), (long) count));
        return this;
    }

    public JpaEntityQueryBuilder<E> havingLessThan(String path, int count) {
        criteriaQuery.having(criteriaBuilder.lessThan(criteriaBuilder.count(toJpaPath(path)), (long) count));
        return this;
    }

    public JpaEntityQueryBuilder<E> havingLessThanOrEqualTo(String path, int count) {
        criteriaQuery.having(criteriaBuilder.lessThanOrEqualTo(criteriaBuilder.count(toJpaPath(path)), (long) count));
        return this;
    }

    //PostgreSQL expects EXTRACT(YEAR FROM column) (note the FROM keyword, not a comma).
    public JpaEntityQueryBuilder<E> isYearEqual(String path, Integer year) {
        if (Objects.nonNull(year)) {
            predicates.add(criteriaBuilder.equal(
                    criteriaBuilder.function("DATE_PART",
                            Integer.class,
                            criteriaBuilder.literal("YEAR"),
                            toJpaPath(path)), year));
        }
        return this;
    }

    public JpaEntityQueryBuilder<E> isMonthEqual(String path, Integer month) {
        if (Objects.nonNull(month)) {
            predicates.add(criteriaBuilder.equal(
                    criteriaBuilder.function("DATE_PART",
                            Integer.class,
                            criteriaBuilder.literal("MONTH"),
                            toJpaPath(path)), month));
        }
        return this;
    }

    public JpaEntityQueryBuilder<E> isDayEqual(String path, Integer day) {
        if (Objects.nonNull(day)) {
            predicates.add(criteriaBuilder.equal(
                    criteriaBuilder.function("DATE_PART",
                            Integer.class,
                            criteriaBuilder.literal("DAY"),
                            toJpaPath(path)), day));
        }
        return this;
    }

    public JpaEntityQueryBuilder<E> setJoinType(JoinType joinType) {
        this.joinType = joinType;
        return this;
    }
}


@FunctionalInterface
interface EqualPredicate extends Serializable {
    Optional<Predicate> get();//throws Exception;
}

