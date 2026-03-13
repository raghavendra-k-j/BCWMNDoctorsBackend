package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.QueryStaffsReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffListItem;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static sentia.aryamba.clinic_mgmt.core.utils.JPAQueries.applyPagingIfFinite;

@Repository
@RequiredArgsConstructor
public class QueryStaffsRepoImpl implements QueryStaffsRepo {

    private final EntityManager em;

    private static final Pattern SALUTATION_PATTERN = Pattern.compile("^([A-Za-z]+)\\.?\\s+(.+)$");

    private static final String QUERY_DATA_TPL = """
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
                s.isActive,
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
            ORDER BY s.createdAt DESC, s.staffId DESC
            """;

    private static final String QUERY_COUNT_TPL = """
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

    private String buildWhereClause(Map<String, Object> filters) {
        StringJoiner joiner = new StringJoiner(" ");

        if (filters.containsKey("searchQuery")) {
            joiner.add("AND (")
                    // ID search
                    .add("s.staffId = :staffId OR")
                    // Standard field searches
                    .add("LOWER(s.firstName) LIKE LOWER(CONCAT('%', :searchQuery, '%')) OR")
                    .add("LOWER(s.lastName) LIKE LOWER(CONCAT('%', :searchQuery, '%')) OR")
                    .add("LOWER(CONCAT(s.firstName, ' ', s.lastName)) LIKE LOWER(CONCAT('%', :searchQuery, '%')) OR")
                    .add("LOWER(s.username) LIKE LOWER(CONCAT('%', :searchQuery, '%')) OR")
                    .add("LOWER(s.email) LIKE LOWER(CONCAT('%', :searchQuery, '%')) OR")
                    .add("LOWER(s.phone) LIKE LOWER(CONCAT('%', :searchQuery, '%'))");

            // Salutation-aware name search — only added when input matches "Dr Rahul", "Ms. Sanjana Sharma" etc.
            if (filters.containsKey("detectedSalutation")) {
                joiner.add("OR (LOWER(s.salutation) = LOWER(:detectedSalutation)")
                        .add("AND (")
                        .add("LOWER(s.firstName) LIKE LOWER(CONCAT('%', :nameAfterSalutation, '%')) OR")
                        .add("LOWER(s.lastName) LIKE LOWER(CONCAT('%', :nameAfterSalutation, '%')) OR")
                        .add("LOWER(CONCAT(s.firstName, ' ', s.lastName)) LIKE LOWER(CONCAT('%', :nameAfterSalutation, '%'))")
                        .add("))");
            }

            joiner.add(")");
        }

        if (filters.containsKey("isActive")) {
            joiner.add("AND s.isActive = :isActive");
        }

        if (filters.containsKey("roleIds")) {
            joiner.add("AND s.roleId IN :roleIds");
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
    public PagedDbRes<StaffListItem> queryStaffs(QueryStaffsReq req) {
        Map<String, Object> filters = new HashMap<>();
        filters.put("facilityId", req.getFacilityId());

        if (StringUtils.isNotBlank(req.getSearchQuery())) {
            String searchQuery = req.getSearchQuery().trim();
            filters.put("searchQuery", searchQuery);

            // ID search — strip leading '#' if present
            String staffIdQuery = searchQuery.startsWith("#")
                    ? searchQuery.substring(1)
                    : searchQuery;
            filters.put("staffId", staffIdQuery);

            // Salutation-aware name search
            // Handles: "Dr Rahul", "Dr. Rahul Sharma", "Ms. Sanjana" etc.
            Matcher salutationMatcher = SALUTATION_PATTERN.matcher(searchQuery);
            if (salutationMatcher.matches()) {
                filters.put("detectedSalutation", salutationMatcher.group(1).trim());
                filters.put("nameAfterSalutation", salutationMatcher.group(2).trim());
            }
        }

        if (req.getIsActive() != null) {
            filters.put("isActive", req.getIsActive());
        }
        if (req.getRoleIds() != null && !req.getRoleIds().isEmpty()) {
            filters.put("roleIds", req.getRoleIds());
        }

        String dataJpql = buildJpql(QUERY_DATA_TPL, filters);
        String countJpql = buildJpql(QUERY_COUNT_TPL, filters);

        TypedQuery<StaffListItem> dataQuery = em.createQuery(dataJpql, StaffListItem.class);
        bindParams(dataQuery, filters);
        applyPagingIfFinite(dataQuery, req.getPageNumber(), req.getPageSize());
        List<StaffListItem> content = dataQuery.getResultList();

        TypedQuery<Long> countQuery = em.createQuery(countJpql, Long.class);
        bindParams(countQuery, filters);
        Long total = countQuery.getSingleResult();

        return new PagedDbRes<>(content, total);
    }
}