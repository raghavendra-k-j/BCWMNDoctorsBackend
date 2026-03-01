package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortDirection;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.QueryMedHistoryReq;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.projs.MedHistoryMasterListProj;

import java.util.HashMap;
import java.util.Map;

/**
 * Custom JPA repository implementation for dynamic querying of MedHistoryMaster records.
 * Code Review: COMPLETED
 */
@Repository
@Slf4j
public class QueryMedHistoryMasterRepoImpl implements QueryMedHistoryMasterRepo {

    private static final String DATA_QUERY_TEMPLATE = """
            SELECT new sentia.aryamba.clinic_mgmt.modules.visits.medhistory.projs.MedHistoryMasterListProj(
                m.medHistoryMasterId, m.category, m.name, m.inputType,
                m.displayDefault, m.displayOrder, m.noOptionLabel, m.noOptionPosition,
                m.isActive, m.createdAt
            )
            FROM MedHistoryMasterEntity m
            WHERE m.facilityId = :facilityId
            ${additionalWhere}
            ORDER BY ${orderBy}
            """;

    private static final String COUNT_QUERY_TEMPLATE = """
            SELECT COUNT(m.medHistoryMasterId)
            FROM MedHistoryMasterEntity m
            WHERE m.facilityId = :facilityId
            ${additionalWhere}
            """;

    private static final String DEFAULT_ORDER_BY = "m.category, m.displayOrder ASC, m.name ASC";

    // Sort columns whitelist - only these fields can be used for sorting
    private static final Map<String, String> SORT_COLUMNS = Map.ofEntries(
        Map.entry("category", "m.category"),
        Map.entry("name", "m.name"),
        Map.entry("displayOrder", "m.displayOrder"),
        Map.entry("displayDefault", "m.displayDefault"),
        Map.entry("isActive", "m.isActive"),
        Map.entry("createdAt", "m.createdAt")
    );

    @PersistenceContext
    private EntityManager em;

    /**
     * Orchestrates the paginated search by building dynamic JPQL
     * and executing both data and count queries.
     */
    @Override
    public PagedDbRes<MedHistoryMasterListProj> queryMedHistoryMaster(Long facilityId, QueryMedHistoryReq req) {
        Map<String, String> placeholders = buildPlaceholders(req);
        Map<String, Object> params = buildQueryParams(facilityId, req);

        String dataJpql = StringSubstitutor.replace(DATA_QUERY_TEMPLATE, placeholders);
        String countJpql = StringSubstitutor.replace(COUNT_QUERY_TEMPLATE, placeholders);

        TypedQuery<MedHistoryMasterListProj> dataQuery = em.createQuery(dataJpql, MedHistoryMasterListProj.class);
        setQueryParams(dataQuery, params);

        // Apply pagination only if ignorePagination is not explicitly set to true
        if (req.getIgnorePagination() == null || !req.getIgnorePagination()) {
            dataQuery.setFirstResult(req.getPageNumber() * req.getPageSize());
            dataQuery.setMaxResults(req.getPageSize());
        }

        TypedQuery<Long> countQuery = em.createQuery(countJpql, Long.class);
        setQueryParams(countQuery, params);

        return new PagedDbRes<>(dataQuery.getResultList(), countQuery.getSingleResult());
    }

    /**
     * Constructs the conditional 'WHERE' clause fragments based
     * on the filters provided in the request object.
     */
    private Map<String, String> buildPlaceholders(QueryMedHistoryReq req) {
        Map<String, String> placeholders = new HashMap<>();

        // Handle sorting with multiple criteria
        if (req.getSortCriteria() != null && !req.getSortCriteria().isEmpty()) {
            String orderBy = buildOrderByClause(req.getSortCriteria());
            if (orderBy != null) {
                placeholders.put("orderBy", orderBy);
            } else {
                placeholders.put("orderBy", DEFAULT_ORDER_BY);
            }
        } else {
            placeholders.put("orderBy", DEFAULT_ORDER_BY);
        }

        StringBuilder where = new StringBuilder();

        if (req.getCategories() != null && !req.getCategories().isEmpty()) {
            where.append(" AND m.category IN :categories");
        }
        if (req.getIsActive() != null) {
            where.append(" AND m.isActive = :isActive");
        }
        if (req.getDisplayDefault() != null) {
            where.append(" AND m.displayDefault = :displayDefault");
        }
        if (req.getSearchQuery() != null && !req.getSearchQuery().isBlank()) {
            where.append(" AND LOWER(m.name) LIKE :searchLike");
        }

        placeholders.put("additionalWhere", where.toString());
        return placeholders;
    }

    /**
     * Builds the ORDER BY clause from the provided sort criteria.
     * Only whitelisted columns are allowed for security (SQL injection prevention).
     */
    private String buildOrderByClause(java.util.List<SortCriteria> sortCriteriaList) {
        if (sortCriteriaList == null || sortCriteriaList.isEmpty()) {
            return null;
        }

        StringBuilder orderBy = new StringBuilder();
        boolean first = true;

        for (SortCriteria sortCriteria : sortCriteriaList) {
            if (sortCriteria.getField() == null || sortCriteria.getField().trim().isEmpty()) {
                continue;
            }

            String columnMapping = SORT_COLUMNS.get(sortCriteria.getField());
            if (columnMapping == null) {
                // Skip invalid sort fields (security - prevents SQL injection)
                continue;
            }

            if (!first) {
                orderBy.append(", ");
            }
            first = false;

            orderBy.append(columnMapping);
            orderBy.append(" ");
            orderBy.append(sortCriteria.getDirection() != null ? sortCriteria.getDirection().name() : SortDirection.ASC.name());
        }

        return !orderBy.isEmpty() ? orderBy.toString() : null;
    }

    /**
     * Maps request values to a parameter map, ensuring search
     * queries are lower-cased and wrapped in wildcards.
     */
    private Map<String, Object> buildQueryParams(Long facilityId, QueryMedHistoryReq req) {
        Map<String, Object> params = new HashMap<>();
        params.put("facilityId", facilityId);

        if (req.getCategories() != null && !req.getCategories().isEmpty()) {
            params.put("categories", req.getCategories());
        }
        if (req.getIsActive() != null) {
            params.put("isActive", req.getIsActive());
        }
        if (req.getDisplayDefault() != null) {
            params.put("displayDefault", req.getDisplayDefault());
        }
        if (req.getSearchQuery() != null && !req.getSearchQuery().isBlank()) {
            params.put("searchLike", "%" + req.getSearchQuery().toLowerCase() + "%");
        }
        return params;
    }

    /**
     * Iterates through the parameters required by the compiled JPQL
     * and binds them from the provided parameter map.
     */
    private void setQueryParams(TypedQuery<?> query, Map<String, Object> params) {
        query.getParameters().forEach(p -> {
            if (p.getName() != null && params.containsKey(p.getName())) {
                query.setParameter(p.getName(), params.get(p.getName()));
            }
        });
    }
}