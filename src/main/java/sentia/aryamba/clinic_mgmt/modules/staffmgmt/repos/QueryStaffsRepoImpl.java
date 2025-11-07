package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffListItem;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.specs.QueryStaffSpecs;

import java.util.List;

@Repository
public class QueryStaffsRepoImpl implements QueryStaffsRepo {

    @PersistenceContext
    private EntityManager em;

    @Override
    public PagedDbRes<StaffListItem> queryStaffs(QueryStaffSpecs specs) {
        StringBuilder dataJpql = new StringBuilder()
                .append("SELECT new sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffListItem(")
                .append("  s.id, ")
                .append("  s.code, ")
                .append("  s.firstName, ")
                .append("  s.lastName, ")
                .append("  s.email, ")
                .append("  s.username, ")
                .append("  s.phone, ")
                .append("  s.profilePictureUrl, ")
                .append("  r.name, ")
                .append("  s.isActive, ")
                .append("  d.speciality, ")
                .append("  d.qualification, ")
                .append("  d.registrationNo, ")
                .append("  d.careerStartDate, ")
                .append("  d.joinDate, ")
                .append("  d.yearsOfExperience, ")
                .append("  s.createdAt")
                .append(") FROM ").append(StaffEntity.class.getName()).append(" s ")
                .append(" LEFT JOIN ").append(RoleEntity.class.getName()).append(" r ON s.roleId = r.id ")
                .append(" LEFT JOIN ").append(DoctorEntity.class.getName()).append(" d ON s.id = d.staffId ");

        queryStaffsAppendWhere(dataJpql, specs);
        dataJpql.append(" ORDER BY s.firstName ASC, s.lastName ASC, s.id DESC");

        TypedQuery<StaffListItem> dataQuery = em.createQuery(dataJpql.toString(), StaffListItem.class);
        queryStaffsBindParams(dataQuery, specs);
        dataQuery.setFirstResult(specs.getPageNumber() * specs.getPageSize());
        dataQuery.setMaxResults(specs.getPageSize());
        List<StaffListItem> content = dataQuery.getResultList();

        StringBuilder countJpql = new StringBuilder()
                .append("SELECT COUNT(s.id) FROM ").append(StaffEntity.class.getName()).append(" s ")
                .append(" LEFT JOIN ").append(RoleEntity.class.getName()).append(" r ON s.roleId = r.id ")
                .append(" LEFT JOIN ").append(DoctorEntity.class.getName()).append(" d ON s.id = d.staffId ");

        queryStaffsAppendWhere(countJpql, specs);

        TypedQuery<Long> countQuery = em.createQuery(countJpql.toString(), Long.class);
        queryStaffsBindParams(countQuery, specs);
        Long total = countQuery.getSingleResult();

        return new PagedDbRes<>(content, total);
    }

    private void queryStaffsAppendWhere(StringBuilder jpql, QueryStaffSpecs specs) {
        jpql.append(" WHERE s.facilityId = :fid AND s.branchId = :bid ");

        String q = StringUtils.trimToNull(specs.getSearchQuery());
        if (StringUtils.isNotBlank(q)) {
            jpql.append(" AND (")
                    .append("  LOWER(s.firstName) LIKE LOWER(CONCAT('%', :q, '%')) ")
                    .append("  OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', :q, '%')) ")
                    .append("  OR LOWER(CONCAT(s.firstName, ' ', s.lastName)) LIKE LOWER(CONCAT('%', :q, '%')) ")
                    .append("  OR LOWER(s.username) LIKE LOWER(CONCAT('%', :q, '%')) ")
                    .append("  OR LOWER(s.email) LIKE LOWER(CONCAT('%', :q, '%')) ")
                    .append("  OR LOWER(s.phone) LIKE LOWER(CONCAT('%', :q, '%')) ")
                    .append(") ");
        }

        if (specs.getIsActive() != null) {
            jpql.append(" AND s.isActive = :isActive ");
        }

        if (specs.getRoleIds() != null && !specs.getRoleIds().isEmpty()) {
            jpql.append(" AND s.roleId IN :roleIds ");
        }
    }

    private void queryStaffsBindParams(TypedQuery<?> query, QueryStaffSpecs specs) {
        query.setParameter("fid", specs.getFacilityId());
        query.setParameter("bid", specs.getBranchId());

        String q = StringUtils.trimToNull(specs.getSearchQuery());
        if (StringUtils.isNotBlank(q)) {
            query.setParameter("q", q);
        }

        if (specs.getIsActive() != null) {
            query.setParameter("isActive", specs.getIsActive());
        }

        if (specs.getRoleIds() != null && !specs.getRoleIds().isEmpty()) {
            query.setParameter("roleIds", specs.getRoleIds());
        }
    }
}