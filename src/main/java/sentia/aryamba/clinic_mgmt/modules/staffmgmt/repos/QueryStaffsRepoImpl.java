package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortDirection;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffListQueryCriteria;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffListItem;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static sentia.aryamba.clinic_mgmt.core.utils.JPAQueries.applyPagingIfFinite;

/**
 * Repository implementation for production-ready staff list querying.
 * Filtering, search normalization, sorting, and paging are handled here.
 */
@Repository
@RequiredArgsConstructor
public class QueryStaffsRepoImpl implements QueryStaffsRepo {

    private final EntityManager em;

    private static final Pattern SALUTATION_PATTERN = Pattern.compile("^([A-Za-z]+)\\.?\\s+(.+)$");
    private static final String DEFAULT_ORDER_BY = "s.createdAt DESC, s.staffId DESC";
    private static final String STAFF_ID_TIE_BREAKER = "s.staffId DESC";

    private static final String DATA_QUERY_TEMPLATE = """
            SELECT new ${staffListItemClass}(
                s.staffId,
                s.salutation,
                s.firstName,
                s.lastName,
                s.username,
                s.email,
                s.phone,
                s.profilePictureUrl,
                r.name,
                r.isSuperAdmin,
                s.isActive,
                s.accountSetupCompleted,
                d.speciality,
                d.qualification,
                d.registrationNo,
                d.careerStartDate,
                d.yearsOfExperience,
                s.createdAt
            ) FROM ${staffEntity} s
            LEFT JOIN ${roleEntity} r ON s.roleId = r.roleId
            LEFT JOIN ${doctorEntity} d ON s.staffId = d.staffId
            WHERE s.facilityId = :facilityId
              ${whereClause}
            ORDER BY ${orderBy}
            """;

    private static final String COUNT_QUERY_TEMPLATE = """
            SELECT COUNT(s.staffId)
            FROM ${staffEntity} s
            LEFT JOIN ${roleEntity} r ON s.roleId = r.roleId
            LEFT JOIN ${doctorEntity} d ON s.staffId = d.staffId
            WHERE s.facilityId = :facilityId
              ${whereClause}
            """;

    private static final Map<String, String> BASE_PLACEHOLDERS = Map.of(
            "staffListItemClass", StaffListItem.class.getName(),
            "staffEntity", StaffEntity.class.getName(),
            "roleEntity", RoleEntity.class.getName(),
            "doctorEntity", DoctorEntity.class.getName()
    );

    private static final Map<String, String> SORT_COLUMNS = Map.ofEntries(
            Map.entry("staffId", "s.staffId"),
            Map.entry("salutation", "LOWER(s.salutation)"),
            Map.entry("firstName", "LOWER(s.firstName)"),
            Map.entry("lastName", "LOWER(s.lastName)"),
            Map.entry("name", "LOWER(CONCAT(COALESCE(s.firstName, ''), ' ', COALESCE(s.lastName, '')))"),
            Map.entry("username", "LOWER(s.username)"),
            Map.entry("email", "LOWER(s.email)"),
            Map.entry("phone", "s.phone"),
            Map.entry("profilePictureUrl", "LOWER(s.profilePictureUrl)"),
            Map.entry("roleName", "LOWER(r.name)"),
            Map.entry("isSuperAdmin", "r.isSuperAdmin"),
            Map.entry("isActive", "s.isActive"),
            Map.entry("accountSetupCompleted", "s.accountSetupCompleted"),
            Map.entry("speciality", "LOWER(d.speciality)"),
            Map.entry("qualification", "LOWER(d.qualification)"),
            Map.entry("registrationNo", "LOWER(d.registrationNo)"),
            Map.entry("careerStartDate", "d.careerStartDate"),
            Map.entry("yearsOfExperience", "d.yearsOfExperience"),
            Map.entry("createdAt", "s.createdAt")
    );

    /**
     * Queries paged staff list items for the requested facility scope.
     * The repository builds JPQL placeholders and parameters in separate stages.
     */
    @Override
    public PagedDbRes<StaffListItem> queryStaffs(Long facilityId, StaffListQueryCriteria criteria) {
        Map<String, String> placeholders = buildPlaceholders(criteria);
        Map<String, Object> queryParams = buildQueryParams(facilityId, criteria);

        String dataJpql = StringSubstitutor.replace(DATA_QUERY_TEMPLATE, placeholders);
        String countJpql = StringSubstitutor.replace(COUNT_QUERY_TEMPLATE, placeholders);

        List<StaffListItem> content = executeDataQuery(dataJpql, queryParams, criteria);
        Long total = executeCountQuery(countJpql, queryParams);

        return new PagedDbRes<>(content, total);
    }

    /**
     * Builds template placeholders for WHERE and ORDER BY fragments.
     * Unknown sort fields are discarded before JPQL interpolation.
     */
    private Map<String, String> buildPlaceholders(StaffListQueryCriteria criteria) {
        Map<String, String> placeholders = new HashMap<>(BASE_PLACEHOLDERS);
        StringBuilder whereClause = new StringBuilder();

        appendCommonFilters(whereClause, criteria);
        if (StringUtils.isNotBlank(criteria.searchQuery())) {
            whereClause.append(buildSearchFragment(criteria.searchQuery()));
        }

        placeholders.put("whereClause", whereClause.toString());
        placeholders.put("orderBy", buildOrderByClause(criteria.sortCriteria()));
        return placeholders;
    }

    /**
     * Builds query parameters for facility scope, filters,
     * and staff search values used by the generated JPQL.
     */
    private Map<String, Object> buildQueryParams(Long facilityId, StaffListQueryCriteria criteria) {
        Map<String, Object> params = new HashMap<>();
        addCommonFilterParams(params, facilityId, criteria);

        if (StringUtils.isNotBlank(criteria.searchQuery())) {
            addSearchParams(params, criteria.searchQuery());
        }

        return params;
    }

    /**
     * Appends non-search staff filters into the WHERE fragment.
     * Null or empty filters are skipped to keep the JPQL compact.
     */
    private void appendCommonFilters(StringBuilder whereClause, StaffListQueryCriteria criteria) {
        if (criteria.isActive() != null) {
            whereClause.append(" AND s.isActive = :isActive");
        }

        if (criteria.roleIds() != null && !criteria.roleIds().isEmpty()) {
            whereClause.append(" AND s.roleId IN :roleIds");
        }
    }

    /**
     * Adds facility and non-search filter parameters for the query.
     * Only parameters that correspond to active filters are populated.
     */
    private void addCommonFilterParams(
            Map<String, Object> params,
            Long facilityId,
            StaffListQueryCriteria criteria
    ) {
        params.put("facilityId", facilityId);

        if (criteria.isActive() != null) {
            params.put("isActive", criteria.isActive());
        }

        if (criteria.roleIds() != null && !criteria.roleIds().isEmpty()) {
            params.put("roleIds", criteria.roleIds());
        }
    }

    /**
     * Builds the staff search WHERE fragment for id, name, username,
     * email, phone, and salutation-aware matching.
     */
    private String buildSearchFragment(String rawQuery) {
        String query = rawQuery.trim();
        String stripped = query.startsWith("#") ? query.substring(1) : query;
        boolean isNumericId = stripped.matches("\\d+");
        Matcher salutationMatcher = SALUTATION_PATTERN.matcher(query);

        StringJoiner joiner = new StringJoiner(" OR ");
        if (isNumericId) {
            joiner.add("s.staffId = :staffId");
        }

        joiner.add("LOWER(s.firstName) LIKE LOWER(CONCAT('%', :searchQuery, '%'))")
                .add("LOWER(s.lastName) LIKE LOWER(CONCAT('%', :searchQuery, '%'))")
                .add("LOWER(CONCAT(s.firstName, ' ', s.lastName)) LIKE LOWER(CONCAT('%', :searchQuery, '%'))")
                .add("LOWER(s.username) LIKE LOWER(CONCAT('%', :searchQuery, '%'))")
                .add("LOWER(s.email) LIKE LOWER(CONCAT('%', :searchQuery, '%'))")
                .add("LOWER(s.phone) LIKE LOWER(CONCAT('%', :searchQuery, '%'))");

        if (salutationMatcher.matches()) {
            joiner.add("""
                    (LOWER(s.salutation) = LOWER(:detectedSalutation)
                     AND (
                         LOWER(s.firstName) LIKE LOWER(CONCAT('%', :nameAfterSalutation, '%'))
                         OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', :nameAfterSalutation, '%'))
                         OR LOWER(CONCAT(s.firstName, ' ', s.lastName)) LIKE LOWER(CONCAT('%', :nameAfterSalutation, '%'))
                     ))""");
        }

        return " AND (" + joiner + ")";
    }

    /**
     * Adds search-related query parameters that match the generated
     * search fragment for id and salutation-aware lookups.
     */
    private void addSearchParams(Map<String, Object> params, String rawQuery) {
        String query = rawQuery.trim();
        String stripped = query.startsWith("#") ? query.substring(1) : query;

        params.put("searchQuery", query);

        if (stripped.matches("\\d+")) {
            params.put("staffId", Long.parseLong(stripped));
        }

        Matcher salutationMatcher = SALUTATION_PATTERN.matcher(query);
        if (salutationMatcher.matches()) {
            params.put("detectedSalutation", salutationMatcher.group(1).trim());
            params.put("nameAfterSalutation", salutationMatcher.group(2).trim());
        }
    }

    /**
     * Builds a safe ORDER BY clause from whitelisted public sort keys.
     * Nullable columns are sorted with null values last for both directions.
     */
    private String buildOrderByClause(List<SortCriteria> sortCriteriaList) {
        if (sortCriteriaList == null || sortCriteriaList.isEmpty()) {
            return DEFAULT_ORDER_BY;
        }

        StringBuilder orderBy = new StringBuilder();
        boolean hasExplicitStaffIdSort = false;
        for (SortCriteria sortCriteria : sortCriteriaList) {
            if (sortCriteria == null) {
                continue;
            }

            String field = StringUtils.trimToNull(sortCriteria.getField());
            if (field == null) {
                continue;
            }

            String column = SORT_COLUMNS.get(field);
            if (column == null) {
                continue;
            }

            if (!orderBy.isEmpty()) {
                orderBy.append(", ");
            }

            hasExplicitStaffIdSort = hasExplicitStaffIdSort || "staffId".equals(field);
            SortDirection direction = sortCriteria.getDirection() != null
                    ? sortCriteria.getDirection()
                    : SortDirection.ASC;
            orderBy.append(buildNullAwareSortClause(column, direction));
        }

        if (orderBy.isEmpty()) {
            return DEFAULT_ORDER_BY;
        }

        if (!hasExplicitStaffIdSort) {
            orderBy.append(", ").append(STAFF_ID_TIE_BREAKER);
        }

        return orderBy.toString();
    }

    /**
     * Builds a null-last sort clause for the given expression.
     * This keeps nullable columns deterministic across ASC and DESC sorting.
     */
    private String buildNullAwareSortClause(String expression, SortDirection direction) {
        return "CASE WHEN " + expression + " IS NULL THEN 1 ELSE 0 END ASC, "
                + expression + " " + direction.name();
    }

    /**
     * Executes the paged data query using named parameters only.
     * Paging is applied only to the data query, not the count query.
     */
    private List<StaffListItem> executeDataQuery(
            String jpql,
            Map<String, Object> params,
            StaffListQueryCriteria criteria
    ) {
        TypedQuery<StaffListItem> query = em.createQuery(jpql, StaffListItem.class);
        setQueryParams(query, params);
        applyPagingIfFinite(query, criteria.pageNumber(), criteria.pageSize());
        return query.getResultList();
    }

    /**
     * Executes the count query for the same filter set.
     * This returns the total element count for pagination metadata.
     */
    private Long executeCountQuery(String jpql, Map<String, Object> params) {
        TypedQuery<Long> query = em.createQuery(jpql, Long.class);
        setQueryParams(query, params);
        return query.getSingleResult();
    }

    /**
     * Binds only named parameters that actually exist on the query.
     * This avoids mismatches between data and count query parameter sets.
     */
    private void setQueryParams(TypedQuery<?> query, Map<String, Object> params) {
        for (jakarta.persistence.Parameter<?> parameter : query.getParameters()) {
            if (parameter.getName() != null && params.containsKey(parameter.getName())) {
                query.setParameter(parameter.getName(), params.get(parameter.getName()));
            }
        }
    }
}
