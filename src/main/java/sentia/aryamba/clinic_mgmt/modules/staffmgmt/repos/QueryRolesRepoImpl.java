package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleBase;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleListItem;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.specs.LookUpRolesSpecs;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.specs.QueryRolesSpecs;

import java.util.List;

import static sentia.aryamba.clinic_mgmt.core.utils.JPAQueries.applyPagingIfFinite;

@Repository
public class QueryRolesRepoImpl implements QueryRolesRepo {

    @PersistenceContext
    private EntityManager em;

    // region Lookup roles
    @Override
    public List<RoleBase> lookupRoles(LookUpRolesSpecs specs) {
        StringBuilder dataJpql = new StringBuilder()
                .append("SELECT new sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleBase(")
                .append("  r.id, r.type, r.isDefault, r.name")
                .append(") FROM ")
                .append(RoleEntity.class.getName())
                .append(" r ");

        lookupRolesAppendWhere(dataJpql, specs);
        dataJpql.append(" ORDER BY r.name ASC, r.id DESC");

        TypedQuery<RoleBase> dataQuery = em.createQuery(dataJpql.toString(), RoleBase.class);
        lookupRolesBindParams(dataQuery, specs);

        List<RoleBase> content = dataQuery.getResultList();

        return content;
    }
    // endregion

    // region Query roles
    @Override
    public PagedDbRes<RoleListItem> queryRoles(QueryRolesSpecs specs) {
        StringBuilder dataJpql = new StringBuilder()
                .append("SELECT new sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleListItem(")
                .append("  r.id, ")
                .append("  r.type, ")
                .append("  r.isDefault, ")
                .append("  r.name, ")
                .append("  r.description, ")
                .append("  r.isActive, ")
                .append("  (SELECT COUNT(s.id) ")
                .append("     FROM sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity s ")
                .append("    WHERE s.roleId = r.id), ")
                .append("  r.createdAt")
                .append(") FROM ")
                .append(RoleEntity.class.getName())
                .append(" r ");

        queryRolesAppendWhere(dataJpql, specs);
        dataJpql.append(" ORDER BY r.name ASC, r.id DESC");

        TypedQuery<RoleListItem> dataQuery = em.createQuery(dataJpql.toString(), RoleListItem.class);
        queryRolesBindParams(dataQuery, specs);
        applyPagingIfFinite(dataQuery, specs.getPageNumber(), specs.getPageSize());

        List<RoleListItem> content = dataQuery.getResultList();

        StringBuilder countJpql = new StringBuilder()
                .append("SELECT COUNT(r.id) FROM ")
                .append(RoleEntity.class.getName())
                .append(" r ");
        queryRolesAppendWhere(countJpql, specs);

        TypedQuery<Long> countQuery = em.createQuery(countJpql.toString(), Long.class);
        queryRolesBindParams(countQuery, specs);
        Long total = countQuery.getSingleResult();

        return new PagedDbRes<>(content, total);
    }
    // endregion

    // region Lookup roles helpers
    private void lookupRolesAppendWhere(StringBuilder jpql, LookUpRolesSpecs specs) {
        String q = StringUtils.trimToNull(specs.getSearchQuery());
        jpql.append(" WHERE r.facilityId = :fid AND r.branchId = :bid ");
        if (StringUtils.isNotBlank(q)) {
            jpql.append(" AND LOWER(r.name) LIKE LOWER(CONCAT('%', :q, '%')) ");
        }
        if (specs.getIsActive() != null) {
            jpql.append(" AND r.isActive = :isActive ");
        }
        if (specs.getTypes() != null && !specs.getTypes().isEmpty()) {
            jpql.append(" AND r.type IN :types ");
        }
    }

    private void lookupRolesBindParams(TypedQuery<?> query, LookUpRolesSpecs specs) {
        query.setParameter("fid", specs.getFacilityId());
        query.setParameter("bid", specs.getBranchId());
        String q = StringUtils.trimToNull(specs.getSearchQuery());
        if (StringUtils.isNotBlank(q)) {
            query.setParameter("q", q);
        }
        if (specs.getIsActive() != null) {
            query.setParameter("isActive", specs.getIsActive());
        }
        if (specs.getTypes() != null && !specs.getTypes().isEmpty()) {
            query.setParameter("types", specs.getTypes());
        }
    }
    // endregion

    // region Query roles helpers
    private void queryRolesAppendWhere(StringBuilder jpql, QueryRolesSpecs specs) {
        jpql.append(" WHERE r.facilityId = :fid AND r.branchId = :bid ");

        String q = StringUtils.trimToNull(specs.getSearchQuery());
        if (StringUtils.isNotBlank(q)) {
            jpql.append(" AND LOWER(r.name) LIKE LOWER(CONCAT('%', :q, '%')) ");
        }
        if (specs.getRoleTypes() != null && !specs.getRoleTypes().isEmpty()) {
            jpql.append(" AND r.type IN :types ");
        }
        if (specs.getIsActive() != null) {
            jpql.append(" AND r.isActive = :isActive ");
        }
    }

    private void queryRolesBindParams(TypedQuery<?> query, QueryRolesSpecs specs) {
        query.setParameter("fid", specs.getFacilityId());
        query.setParameter("bid", specs.getBranchId());

        String q = StringUtils.trimToNull(specs.getSearchQuery());
        if (StringUtils.isNotBlank(q)) {
            query.setParameter("q", q);
        }
        if (specs.getRoleTypes() != null && !specs.getRoleTypes().isEmpty()) {
            query.setParameter("types", specs.getRoleTypes());
        }
        if (specs.getIsActive() != null) {
            query.setParameter("isActive", specs.getIsActive());
        }
    }
    // endregion
}
