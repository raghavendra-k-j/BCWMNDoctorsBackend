package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.LookupRolesReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.QueryRolesReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleBase;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleListItem;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

import static sentia.aryamba.clinic_mgmt.core.utils.JPAQueries.applyPagingIfFinite;

@Repository
@RequiredArgsConstructor
public class QueryRolesRepoImpl implements QueryRolesRepo {

    private final EntityManager em;

    private static final String LOOKUP_QUERY_JPQL_TEMPLATE = """
            SELECT new ${roleBaseClass}(
              r.roleId, r.type, r.isDefault, r.isSuperAdmin, r.name
            ) FROM ${roleEntity} r
            WHERE r.facilityId = :facilityId
              ${whereClause}
            ORDER BY r.name ASC, r.roleId DESC
            """;

    private static final String QUERY_DATA_TPL = """
            SELECT new ${roleListItemClass}(
              r.roleId,
              r.type,
              r.isDefault,
              r.isSuperAdmin,
              r.name,
              r.description,
              r.isActive,
              (SELECT COUNT(s.staffId)
                 FROM ${staffEntity} s
                WHERE s.roleId = r.roleId),
              r.createdAt
            ) FROM ${roleEntity} r
            WHERE r.facilityId = :facilityId
              ${whereClause}
            ORDER BY r.createdAt DESC, r.roleId DESC
            """;

    private static final String QUERY_COUNT_TPL = """
            SELECT COUNT(r.roleId) FROM ${roleEntity} r
            WHERE r.facilityId = :facilityId
              ${whereClause}
            """;

    private static final Map<String, String> BASE_PLACEHOLDERS = Map.of(
            "roleBaseClass", RoleBase.class.getName(),
            "roleListItemClass", RoleListItem.class.getName(),
            "roleEntity", RoleEntity.class.getName(),
            "staffEntity", StaffEntity.class.getName()
    );

    private String buildWhereClause(Map<String, Object> filters) {
        StringJoiner joiner = new StringJoiner(" ");
        if (filters.containsKey("searchQuery")) {
            joiner.add("AND LOWER(r.name) LIKE LOWER(CONCAT('%', :searchQuery, '%'))");
        }
        if (filters.containsKey("isActive")) {
            joiner.add("AND r.isActive = :isActive");
        }
        if (filters.containsKey("roleTypes")) {
            joiner.add("AND r.type IN :roleTypes");
        }
        return joiner.toString();
    }

    private String buildJpql(String template, Map<String, Object> filters) {
        Map<String, String> ph = new HashMap<>(BASE_PLACEHOLDERS);
        ph.put("whereClause", buildWhereClause(filters));
        return StringSubstitutor.replace(template, ph);
    }

    private void bindParams(TypedQuery<?> query, Map<String, Object> filters) {
        for (Map.Entry<String, Object> entry : filters.entrySet()) {
            query.setParameter(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public List<RoleBase> lookupRoles(LookupRolesReq req) {
        Map<String, Object> filters = new HashMap<>();
        filters.put("facilityId", req.getFacilityId());
        if (StringUtils.isNotBlank(req.getSearchQuery())) {
            filters.put("searchQuery", req.getSearchQuery());
        }
        if (req.getIsActive() != null) {
            filters.put("isActive", req.getIsActive());
        }
        if (req.getRoleTypes() != null && !req.getRoleTypes().isEmpty()) {
            filters.put("roleTypes", req.getRoleTypes());
        }
        String jpql = buildJpql(LOOKUP_QUERY_JPQL_TEMPLATE, filters);
        TypedQuery<RoleBase> query = em.createQuery(jpql, RoleBase.class);
        bindParams(query, filters);
        return query.getResultList();
    }

    @Override
    public PagedDbRes<RoleListItem> queryRoles(QueryRolesReq req) {
        Map<String, Object> filters = new HashMap<>();
        filters.put("facilityId", req.getFacilityId());
        if (StringUtils.isNotBlank(req.getSearchQuery())) {
            filters.put("searchQuery", req.getSearchQuery());
        }
        if (req.getIsActive() != null) {
            filters.put("isActive", req.getIsActive());
        }
        if (req.getRoleTypes() != null && !req.getRoleTypes().isEmpty()) {
            filters.put("roleTypes", req.getRoleTypes());
        }
        String dataJpql = buildJpql(QUERY_DATA_TPL, filters);
        String countJpql = buildJpql(QUERY_COUNT_TPL, filters);

        TypedQuery<RoleListItem> dataQuery = em.createQuery(dataJpql, RoleListItem.class);
        bindParams(dataQuery, filters);
        applyPagingIfFinite(dataQuery, req.getPageNumber(), req.getPageSize());
        List<RoleListItem> content = dataQuery.getResultList();

        TypedQuery<Long> countQuery = em.createQuery(countJpql, Long.class);
        bindParams(countQuery, filters);
        Long total = countQuery.getSingleResult();

        return new PagedDbRes<>(content, total);
    }
}
