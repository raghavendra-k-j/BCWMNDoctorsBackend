package sentia.aryamba.clinic_mgmt.modules.facility_branch.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortBuilder;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortDirection;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.models.BranchListItem;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.specs.QueryBranchesSpecs;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Query Branches Repository Implementation for Complex Queries.
 * Code Review: COMPLETED
 */
@Repository
@Slf4j
public class QueryBranchesRepoImpl implements QueryBranchesRepo {

    @PersistenceContext
    private EntityManager em;

    private static final String DATA_QUERY_TEMPLATE = """
            SELECT new sentia.aryamba.clinic_mgmt.modules.facility_branch.models.BranchListItem(
                b.branchId, b.facilityId, b.type, b.name,
                b.city, b.contactNumber, b.isActive,
                b.createdAt
            )
            FROM BranchEntity b
            WHERE 1=1
            ${additionalWhere}
            ORDER BY ${orderBy}
            """;

    private static final String COUNT_QUERY_TEMPLATE = """
            SELECT COUNT(b.branchId)
            FROM BranchEntity b
            WHERE 1=1
            ${additionalWhere}
            """;

    private static final Map<String, String> SORT_FIELDS = Map.ofEntries(
            Map.entry("branchId", "b.branchId"),
            Map.entry("name", "b.name"),
            Map.entry("city", "b.city"),
            Map.entry("createdAt", "b.createdAt"),
            Map.entry("isActive", "b.isActive")
    );

    private static final List<SortCriteria> DEFAULT_SORT = List.of(
            new SortCriteria("createdAt", SortDirection.DESC),
            new SortCriteria("branchId", SortDirection.DESC)
    );

    private static final String DEFAULT_ORDER_BY = "b.createdAt DESC, b.branchId DESC";

    private static final String FACILITY_FRAGMENT = " AND b.facilityId = :facilityId";
    private static final String IS_ACTIVE_FRAGMENT = " AND b.isActive = :isActive";

    private static final String SEARCH_FRAGMENT = " AND LOWER(b.name) LIKE LOWER(CONCAT('%', :searchQuery, '%'))";

    @Override
    public PagedDbRes<BranchListItem> queryBranches(QueryBranchesSpecs specs) {
        String orderBy = buildOrderBy(specs);
        Map<String, String> placeholders = buildPlaceholders(specs, orderBy);
        Map<String, Object> queryParams = buildQueryParams(specs);

        String dataQuery = StringSubstitutor.replace(DATA_QUERY_TEMPLATE, placeholders);
        String countQuery = StringSubstitutor.replace(COUNT_QUERY_TEMPLATE, placeholders);

        List<BranchListItem> results = executeDataQuery(dataQuery, queryParams, specs);
        Long total = executeCountQuery(countQuery, queryParams);

        return new PagedDbRes<>(results, total);
    }

    private String buildOrderBy(QueryBranchesSpecs specs) {
        SortBuilder sortBuilder = new SortBuilder(SORT_FIELDS, DEFAULT_SORT);
        String orderBy = sortBuilder.buildOrderBy(specs.getSort());
        return orderBy != null ? orderBy : DEFAULT_ORDER_BY;
    }

    private Map<String, String> buildPlaceholders(QueryBranchesSpecs specs, String orderBy) {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("orderBy", orderBy);

        StringBuilder additionalWhere = new StringBuilder();

        if (specs.getFacilityId() != null) {
            additionalWhere.append(FACILITY_FRAGMENT);
        }

        if (specs.getIsActive() != null) {
            additionalWhere.append(IS_ACTIVE_FRAGMENT);
        }

        if (specs.getSearchQuery() != null && !specs.getSearchQuery().isBlank()) {
            additionalWhere.append(SEARCH_FRAGMENT);
        }

        placeholders.put("additionalWhere", additionalWhere.toString());
        return placeholders;
    }

    private Map<String, Object> buildQueryParams(QueryBranchesSpecs specs) {
        Map<String, Object> params = new HashMap<>();

        if (specs.getFacilityId() != null) {
            params.put("facilityId", specs.getFacilityId());
        }

        if (specs.getIsActive() != null) {
            params.put("isActive", specs.getIsActive());
        }

        if (specs.getSearchQuery() != null && !specs.getSearchQuery().isBlank()) {
            params.put("searchQuery", specs.getSearchQuery());
        }

        return params;
    }

    private List<BranchListItem> executeDataQuery(String jpql, Map<String, Object> params, QueryBranchesSpecs specs) {
        TypedQuery<BranchListItem> query = em.createQuery(jpql, BranchListItem.class);
        params.forEach(query::setParameter);
        query.setFirstResult(specs.getPageNumber() * specs.getPageSize());
        query.setMaxResults(specs.getPageSize());
        return query.getResultList();
    }

    private Long executeCountQuery(String jpql, Map<String, Object> params) {
        TypedQuery<Long> query = em.createQuery(jpql, Long.class);
        params.forEach(query::setParameter);
        return query.getSingleResult();
    }
}
