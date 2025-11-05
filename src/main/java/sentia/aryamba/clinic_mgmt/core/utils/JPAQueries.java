package sentia.aryamba.clinic_mgmt.core.utils;

import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;

/**
 * JPA pagination helpers.
 */
public final class JPAQueries {

    private JPAQueries() {
    }

    /**
     * Apply pagination only if pageSize > 0. If pageSize <= 0, pagination is skipped (unpaged).
     * Returns the same query instance for fluent chaining.
     */
    public static <T> TypedQuery<T> applyPagingIfFinite(TypedQuery<T> query, int pageNumber, int pageSize) {
        if (query == null) return null;
        if (pageSize > 0) {
            int safePage = Math.max(0, pageNumber);
            query.setFirstResult(safePage * pageSize);
            query.setMaxResults(pageSize);
        }
        return query;
    }

    /**
     * Non-typed overload for generic Query.
     */
    public static Query applyPagingIfFinite(Query query, int pageNumber, int pageSize) {
        if (query == null) return null;
        if (pageSize > 0) {
            int safePage = Math.max(0, pageNumber);
            query.setFirstResult(safePage * pageSize);
            query.setMaxResults(pageSize);
        }
        return query;
    }
}