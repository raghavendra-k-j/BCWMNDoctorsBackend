package sentia.aryamba.clinic_mgmt.modules.commons.utils;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;

import java.util.*;

/**
 * Lightweight JPQL query builder for dynamic queries with pagination support.
 * <p>
 * Example usage:
 * <pre>
 * var result = JpqlBuilder.from(PatientEntity.class, "p")
 *     .where("p.facilityId = :fid", facilityId)
 *     .where("p.branchId = :bid", branchId)
 *     .whereOr(
 *         "LOWER(p.name) LIKE LOWER(:q)",
 *         "LOWER(p.email) LIKE LOWER(:q)"
 *     ).param("q", "%" + searchQuery + "%")
 *     .orderBy("p.name ASC")
 *     .selectNew(PatientListItem.class, "p.id", "p.name", "p.email")
 *     .getPagedResult(em, pageNumber, pageSize);
 * </pre>
 */
public class JpqlBuilder<T> {

    private final Class<?> entityClass;
    private final String alias;
    private final List<WhereCondition> whereConditions = new ArrayList<>();
    private final Map<String, Object> parameters = new LinkedHashMap<>();
    private String orderByClause;
    private Class<T> selectNewClass;
    private List<String> selectNewFields;

    private JpqlBuilder(Class<?> entityClass, String alias) {
        this.entityClass = entityClass;
        this.alias = alias;
    }

    /**
     * Start building a query from an entity class.
     */
    public static JpqlBuilder<?> from(Class<?> entityClass, String alias) {
        return new JpqlBuilder<>(entityClass, alias);
    }

    /**
     * Add a WHERE condition with parameter binding.
     *
     * @param condition JPQL condition (e.g., "p.name = :name")
     * @param paramValue parameter value
     * @return this builder
     */
    public JpqlBuilder<T> where(String condition, Object paramValue) {
        String paramName = extractParamName(condition);
        whereConditions.add(new WhereCondition(condition, WhereType.AND));
        if (paramName != null && paramValue != null) {
            parameters.put(paramName, paramValue);
        }
        return this;
    }

    /**
     * Add a WHERE condition without automatic parameter binding.
     * Use this when you need to manually bind parameters later.
     */
    public JpqlBuilder<T> where(String condition) {
        whereConditions.add(new WhereCondition(condition, WhereType.AND));
        return this;
    }

    /**
     * Add an OR group of conditions. All conditions in the group will be OR'ed together.
     *
     * @param conditions array of JPQL conditions
     * @return this builder
     */
    public JpqlBuilder<T> whereOr(String... conditions) {
        if (conditions.length > 0) {
            whereConditions.add(new WhereCondition(
                    "(" + String.join(" OR ", conditions) + ")",
                    WhereType.AND
            ));
        }
        return this;
    }

    /**
     * Manually set a parameter value. Use this when conditions share parameters
     * or when you didn't provide a value in the where() method.
     */
    public JpqlBuilder<T> param(String name, Object value) {
        if (value != null) {
            parameters.put(name, value);
        }
        return this;
    }

    /**
     * Set the ORDER BY clause.
     */
    public JpqlBuilder<T> orderBy(String orderBy) {
        this.orderByClause = orderBy;
        return this;
    }

    /**
     * Configure SELECT NEW constructor projection.
     *
     * @param resultClass the class to instantiate
     * @param fields the fields to select (e.g., "p.id", "p.name")
     * @return a typed builder
     */
    @SuppressWarnings("unchecked")
    public <R> JpqlBuilder<R> selectNew(Class<R> resultClass, String... fields) {
        JpqlBuilder<R> typedBuilder = (JpqlBuilder<R>) this;
        typedBuilder.selectNewClass = resultClass;
        typedBuilder.selectNewFields = Arrays.asList(fields);
        return typedBuilder;
    }

    /**
     * Execute the query and return a paginated result.
     * Automatically generates and executes a count query.
     */
    public PagedDbRes<T> getPagedResult(EntityManager em, Integer pageNumber, Integer pageSize) {
        int page = pageNumber != null ? pageNumber : 0;
        int size = pageSize != null ? pageSize : 20;

        // Build and execute data query
        String dataJpql = buildDataQuery();
        TypedQuery<T> dataQuery = em.createQuery(dataJpql, getResultClass());
        bindParameters(dataQuery);
        dataQuery.setFirstResult(page * size);
        dataQuery.setMaxResults(size);

        List<T> content = dataQuery.getResultList();

        // Build and execute count query
        String countJpql = buildCountQuery();
        TypedQuery<Long> countQuery = em.createQuery(countJpql, Long.class);
        bindParameters(countQuery);
        Long total = countQuery.getSingleResult();

        return new PagedDbRes<>(content, total);
    }

    /**
     * Get a typed query without executing it. Useful for custom execution logic.
     */
    public TypedQuery<T> createQuery(EntityManager em) {
        String jpql = buildDataQuery();
        TypedQuery<T> query = em.createQuery(jpql, getResultClass());
        bindParameters(query);
        return query;
    }

    /**
     * Build the data query JPQL string (for debugging/testing).
     */
    public String buildDataQuery() {
        StringBuilder jpql = new StringBuilder();

        // SELECT clause
        if (selectNewClass != null) {
            jpql.append("SELECT new ").append(selectNewClass.getName()).append("(");
            jpql.append(String.join(", ", selectNewFields));
            jpql.append(") ");
        } else {
            jpql.append("SELECT ").append(alias).append(" ");
        }

        // FROM clause
        jpql.append("FROM ").append(entityClass.getName()).append(" ").append(alias).append(" ");

        // WHERE clause
        appendWhereClause(jpql);

        // ORDER BY clause
        if (orderByClause != null) {
            jpql.append("ORDER BY ").append(orderByClause).append(" ");
        }

        return jpql.toString();
    }

    /**
     * Build the count query JPQL string (for debugging/testing).
     */
    public String buildCountQuery() {
        StringBuilder jpql = new StringBuilder();
        jpql.append("SELECT COUNT(").append(alias).append(") ");
        jpql.append("FROM ").append(entityClass.getName()).append(" ").append(alias).append(" ");
        appendWhereClause(jpql);
        return jpql.toString();
    }

    private void appendWhereClause(StringBuilder jpql) {
        if (!whereConditions.isEmpty()) {
            jpql.append("WHERE ");
            for (int i = 0; i < whereConditions.size(); i++) {
                if (i > 0) {
                    jpql.append(" AND ");
                }
                jpql.append(whereConditions.get(i).condition);
            }
            jpql.append(" ");
        }
    }

    private void bindParameters(TypedQuery<?> query) {
        for (Map.Entry<String, Object> entry : parameters.entrySet()) {
            query.setParameter(entry.getKey(), entry.getValue());
        }
    }

    @SuppressWarnings("unchecked")
    private Class<T> getResultClass() {
        if (selectNewClass != null) {
            return selectNewClass;
        }
        return (Class<T>) entityClass;
    }

    /**
     * Extract parameter name from a condition like "p.name = :name".
     * Returns null if no parameter found.
     */
    private String extractParamName(String condition) {
        int colonIndex = condition.indexOf(':');
        if (colonIndex == -1) {
            return null;
        }

        int start = colonIndex + 1;
        int end = start;

        while (end < condition.length() &&
                (Character.isLetterOrDigit(condition.charAt(end)) ||
                        condition.charAt(end) == '_')) {
            end++;
        }

        return end > start ? condition.substring(start, end) : null;
    }

    private static class WhereCondition {
        final String condition;
        final WhereType type;

        WhereCondition(String condition, WhereType type) {
            this.condition = condition;
            this.type = type;
        }
    }

    private enum WhereType {
        AND, OR
    }
}