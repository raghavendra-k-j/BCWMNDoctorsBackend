package sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientListItem;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.specs.QueryPatientsSpecs;

import java.util.List;

@Repository
public class QueryPatientsRepoImpl implements QueryPatientsRepo {

    @PersistenceContext
    private EntityManager em;

    @Override
    public PagedDbRes<PatientListItem> queryPatients(QueryPatientsSpecs specs) {
        StringBuilder dataJpql = new StringBuilder()
                .append("SELECT new sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientListItem(")
                .append("  p.id, ")
                .append("  p.facilityId, ")
                .append("  p.branchId, ")
                .append("  p.name, ")
                .append("  p.photoUrl, ")
                .append("  p.hospitalNo, ")
                .append("  p.dob, ")
                .append("  p.age, ")
                .append("  p.occupation, ")
                .append("  p.addressLine1, ")
                .append("  p.addressLine2, ")
                .append("  p.pincode, ")
                .append("  p.city, ")
                .append("  p.state, ")
                .append("  p.country, ")
                .append("  p.phonePrimary, ")
                .append("  p.phoneSecondary, ")
                .append("  p.whatsappNo, ")
                .append("  p.email, ")
                .append("  p.tacAccept, ")
                .append("  p.tacAcceptedAt, ")
                .append("  p.isActive, ")
                .append("  p.createdAt")
                .append(") FROM ").append(PatientEntity.class.getName()).append(" p ");

        queryPatientsAppendWhere(dataJpql, specs);
        dataJpql.append(" ORDER BY p.name ASC, p.id DESC");

        TypedQuery<PatientListItem> dataQuery = em.createQuery(dataJpql.toString(), PatientListItem.class);
        queryPatientsBindParams(dataQuery, specs);
        dataQuery.setFirstResult(specs.getPageNumber() * specs.getPageSize());
        dataQuery.setMaxResults(specs.getPageSize());
        List<PatientListItem> content = dataQuery.getResultList();

        StringBuilder countJpql = new StringBuilder()
                .append("SELECT COUNT(p.id) FROM ").append(PatientEntity.class.getName()).append(" p ");

        queryPatientsAppendWhere(countJpql, specs);

        TypedQuery<Long> countQuery = em.createQuery(countJpql.toString(), Long.class);
        queryPatientsBindParams(countQuery, specs);
        Long total = countQuery.getSingleResult();

        return new PagedDbRes<>(content, total);
    }

    private void queryPatientsAppendWhere(StringBuilder jpql, QueryPatientsSpecs specs) {
        jpql.append(" WHERE p.facilityId = :fid AND p.branchId = :bid ");

        String q = StringUtils.trimToNull(specs.getSearchQuery());
        if (StringUtils.isNotBlank(q)) {
            jpql.append(" AND (")
                    .append("  LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%')) ")
                    .append("  OR LOWER(p.email) LIKE LOWER(CONCAT('%', :q, '%')) ")
                    .append("  OR LOWER(p.phonePrimary) LIKE LOWER(CONCAT('%', :q, '%')) ")
                    .append("  OR LOWER(p.hospitalNo) LIKE LOWER(CONCAT('%', :q, '%')) ")
                    .append(") ");
        }

        if (specs.getIsActive() != null) {
            jpql.append(" AND p.isActive = :isActive ");
        }
    }

    private void queryPatientsBindParams(TypedQuery<?> query, QueryPatientsSpecs specs) {
        query.setParameter("fid", specs.getFacilityId());
        query.setParameter("bid", specs.getBranchId());

        String q = StringUtils.trimToNull(specs.getSearchQuery());
        if (StringUtils.isNotBlank(q)) {
            query.setParameter("q", q);
        }

        if (specs.getIsActive() != null) {
            query.setParameter("isActive", specs.getIsActive());
        }
    }
}