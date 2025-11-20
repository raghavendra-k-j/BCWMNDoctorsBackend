package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortBuilder;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortDirection;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffListItem;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.specs.QueryStaffSpecs;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class QueryStaffsRepoImpl implements QueryStaffsRepo {

    @PersistenceContext
    private EntityManager em;

    private static final Map<String, String> STAFF_SORT_FIELDS = Map.ofEntries(
            Map.entry("staffId", "s.staffId"),
            Map.entry("firstName", "s.firstName"),
            Map.entry("lastName", "s.lastName"),
            Map.entry("email", "s.email"),
            Map.entry("username", "s.username"),
            Map.entry("phone", "s.phone"),
            Map.entry("profilePictureUrl", "s.profilePictureUrl"),
            Map.entry("roleName", "r.name"),
            Map.entry("isActive", "s.isActive"),
            Map.entry("speciality", "d.speciality"),
            Map.entry("qualification", "d.qualification"),
            Map.entry("registrationNo", "d.registrationNo"),
            Map.entry("careerStartDate", "d.careerStartDate"),
            Map.entry("yearsOfExperience", "d.yearsOfExperience"),
            Map.entry("createdAt", "s.createdAt")
    );

    private static final List<SortCriteria> DEFAULT_SORT = Arrays.asList(
            new SortCriteria("createdAt", SortDirection.DESC),
            new SortCriteria("staffId", SortDirection.DESC)
    );

    private static final String QUERY_STAFF_JPQL_TEMPLATE = """
            SELECT new ${StaffListItem}(s.staffId, s.firstName, s.lastName, s.email, s.username, s.phone,
                s.profilePictureUrl, r.name, s.isActive, d.speciality, d.qualification, d.registrationNo,
                d.careerStartDate, d.yearsOfExperience, s.createdAt)
            FROM ${StaffEntity} s
                LEFT JOIN ${RoleEntity} r ON s.roleId = r.id
                LEFT JOIN ${DoctorEntity} d ON s.staffId = d.staffId
            ${whereClause}
            """;

    private static final String COUNT_JPQL_TEMPLATE = """
            SELECT COUNT(s.staffId)
            FROM ${StaffEntity} s
                LEFT JOIN ${RoleEntity} r ON s.roleId = r.id
                LEFT JOIN ${DoctorEntity} d ON s.staffId = d.staffId
            ${whereClause}
            """;

    @Override
    public PagedDbRes<StaffListItem> queryStaffs(QueryStaffSpecs specs) {
        String whereClause = queryStaffsBuildWhereClause(specs);

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("StaffListItem", StaffListItem.class.getName());
        placeholders.put("StaffEntity", StaffEntity.class.getName());
        placeholders.put("RoleEntity", RoleEntity.class.getName());
        placeholders.put("DoctorEntity", DoctorEntity.class.getName());
        placeholders.put("whereClause", whereClause);

        String jpql = StringSubstitutor.replace(QUERY_STAFF_JPQL_TEMPLATE, placeholders);

        SortBuilder sortBuilder = new SortBuilder(STAFF_SORT_FIELDS, DEFAULT_SORT);
        String orderBy = sortBuilder.buildOrderBy(specs.getSort());
        if (orderBy != null) {
            jpql += " ORDER BY " + orderBy;
        }

        TypedQuery<StaffListItem> dataQuery = em.createQuery(jpql, StaffListItem.class);
        queryStaffsBindParams(dataQuery, specs);
        dataQuery.setFirstResult(specs.getPageNumber() * specs.getPageSize());
        dataQuery.setMaxResults(specs.getPageSize());
        List<StaffListItem> content = dataQuery.getResultList();

        String countJpql = StringSubstitutor.replace(COUNT_JPQL_TEMPLATE, placeholders);
        TypedQuery<Long> countQuery = em.createQuery(countJpql, Long.class);
        queryStaffsBindParams(countQuery, specs);
        Long total = countQuery.getSingleResult();

        return new PagedDbRes<>(content, total);
    }

    private String queryStaffsBuildWhereClause(QueryStaffSpecs specs) {
        StringBuilder where = new StringBuilder();
        where.append("WHERE s.facilityId = :facilityId AND s.branchId = :branchId ");

        String searchQuery = StringUtils.trimToNull(specs.getSearchQuery());
        if (searchQuery != null) {
            where.append(" AND (")
                    .append("LOWER(s.firstName) LIKE LOWER(CONCAT('%', :searchQuery, '%')) OR ")
                    .append("LOWER(s.lastName) LIKE LOWER(CONCAT('%', :searchQuery, '%')) OR ")
                    .append("LOWER(CONCAT(s.firstName, ' ', s.lastName)) LIKE LOWER(CONCAT('%', :searchQuery, '%')) OR ")
                    .append("LOWER(s.username) LIKE LOWER(CONCAT('%', :searchQuery, '%')) OR ")
                    .append("LOWER(s.email) LIKE LOWER(CONCAT('%', :searchQuery, '%')) OR ")
                    .append("LOWER(s.phone) LIKE LOWER(CONCAT('%', :searchQuery, '%')) ")
                    .append(") ");
        }

        if (specs.getIsActive() != null) {
            where.append(" AND s.isActive = :isActive ");
        }

        if (specs.getRoleIds() != null && !specs.getRoleIds().isEmpty()) {
            where.append(" AND s.roleId IN :roleIds ");
        }

        return where.toString();
    }

    private void queryStaffsBindParams(TypedQuery<?> query, QueryStaffSpecs specs) {
        query.setParameter("facilityId", specs.getFacilityId());
        query.setParameter("branchId", specs.getBranchId());

        String searchQuery = StringUtils.trimToNull(specs.getSearchQuery());
        if (searchQuery != null) {
            query.setParameter("searchQuery", searchQuery);
        }
        if (specs.getIsActive() != null) {
            query.setParameter("isActive", specs.getIsActive());
        }
        if (specs.getRoleIds() != null && !specs.getRoleIds().isEmpty()) {
            query.setParameter("roleIds", specs.getRoleIds());
        }
    }
}
