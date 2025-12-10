package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.core.utils.ParseUtils;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptListItem;
import sentia.aryamba.clinic_mgmt.modules.appointments.specs.QueryApptsSpecs;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortBuilder;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortDirection;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Repository
public class QueryApptsRepoImpl implements QueryApptsRepo {

    @PersistenceContext
    private EntityManager em;

        private static final Map<String, String> APPT_SORT_FIELDS = Map.ofEntries(
            Map.entry("apptId", "a.apptId"),
            Map.entry("apptCode", "a.apptCode"),
            Map.entry("apptUid", "a.apptUid"),
            Map.entry("status", "a.status"),
            Map.entry("patientName", "p.name"),
            Map.entry("doctorFirstName", "s.firstName"),
            Map.entry("doctorLastName", "s.lastName"),
            Map.entry("slotStartsAt", "ds.startsAt"),
            Map.entry("slotEndsAt", "ds.endsAt"),
            Map.entry("paymentStatus", "pmt.status"),
            Map.entry("createdAt", "a.createdAt")
        );

    private static final List<SortCriteria> DEFAULT_SORT = Arrays.asList(
            new SortCriteria("createdAt", SortDirection.DESC),
            new SortCriteria("apptId", SortDirection.DESC)
    );

    @Override
    public PagedDbRes<ApptListItem> queryAppts(QueryApptsSpecs specs) {
        if (specs.getPageNumber() == null) specs = new QueryApptsSpecs(specs.getSort(), 0, 10, specs.getSearchQuery(), specs.getFacilityId(), specs.getBranchId(), specs.getDoctorId(), specs.getPatientId(), specs.getStatuses(), specs.getPaymentStatuses(), specs.getSlotStartsAt(), specs.getSlotEndsAt());

        StringBuilder dataJpql = new StringBuilder()
                .append("SELECT new ").append(ApptListItem.class.getName()).append("(")
                .append("a.apptId, a.apptCode, a.apptUid, a.status, p.name, s.firstName, s.lastName, ds.startsAt, ds.endsAt, pmt.status, a.createdAt")
                .append(") FROM ").append(ApptEntity.class.getName()).append(" a ")
                .append(" LEFT JOIN ").append(DoctorEntity.class.getName()).append(" d ON a.doctorId = d.staffId ")
                .append(" LEFT JOIN ").append(StaffEntity.class.getName()).append(" s ON d.staffId = s.staffId ")
                .append(" LEFT JOIN ").append(PatientEntity.class.getName()).append(" p ON a.patientId = p.patientId ")
                .append(" LEFT JOIN ").append(DoctorSlotEntity.class.getName()).append(" ds ON a.slotId = ds.slotId ")
                .append(" LEFT JOIN ").append(ApptPaymentEntity.class.getName()).append(" pmt ON pmt.apptId = a.apptId ");

        queryApptsAppendWhere(dataJpql, specs);

        SortBuilder sortBuilder = new SortBuilder(APPT_SORT_FIELDS, DEFAULT_SORT);
        String orderBy = sortBuilder.buildOrderBy(specs.getSort());
        if (orderBy == null) {
            orderBy = "a.createdAt DESC, a.apptId DESC";
        }
        dataJpql.append(" ORDER BY ").append(orderBy);

        TypedQuery<ApptListItem> dataQuery = em.createQuery(dataJpql.toString(), ApptListItem.class);
        queryApptsBindParams(dataQuery, specs);
        dataQuery.setFirstResult(specs.getPageNumber() * specs.getPageSize());
        dataQuery.setMaxResults(specs.getPageSize());
        List<ApptListItem> content = dataQuery.getResultList();

        StringBuilder countJpql = new StringBuilder()
                .append("SELECT COUNT(a.apptId) FROM ").append(ApptEntity.class.getName()).append(" a ")
                .append(" LEFT JOIN ").append(DoctorEntity.class.getName()).append(" d ON a.doctorId = d.staffId ")
                .append(" LEFT JOIN ").append(StaffEntity.class.getName()).append(" s ON d.staffId = s.staffId ")
                .append(" LEFT JOIN ").append(PatientEntity.class.getName()).append(" p ON a.patientId = p.patientId ")
                .append(" LEFT JOIN ").append(DoctorSlotEntity.class.getName()).append(" ds ON a.slotId = ds.slotId ")
                .append(" LEFT JOIN ").append(ApptPaymentEntity.class.getName()).append(" pmt ON pmt.apptId = a.apptId ");

        queryApptsAppendWhere(countJpql, specs);

        TypedQuery<Long> countQuery = em.createQuery(countJpql.toString(), Long.class);
        queryApptsBindParams(countQuery, specs);
        Long total = countQuery.getSingleResult();

        return new PagedDbRes<>(content, total);
    }

    private void queryApptsAppendWhere(StringBuilder jpql, QueryApptsSpecs specs) {
        jpql.append(" WHERE 1=1");

        //TODO: Add after implementing proper branch/facility filtering
//        if (specs.getFacilityId() != null) {
//            jpql.append(" AND s.facilityId = :fid");
//        }
//        if (specs.getBranchId() != null) {
//            jpql.append(" AND s.branchId = :bid");
//        }
        if (specs.getDoctorId() != null) {
            jpql.append(" AND a.doctorId = :doctorId");
        }
        if (specs.getPatientId() != null) {
            jpql.append(" AND a.patientId = :patientId");
        }
        if (specs.getStatuses() != null && !specs.getStatuses().isEmpty()) {
            jpql.append(" AND a.status IN :statuses");
        }
        if (specs.getPaymentStatuses() != null && !specs.getPaymentStatuses().isEmpty()) {
            jpql.append(" AND pmt.status IN :paymentStatuses");
        }
        if (specs.getSlotStartsAt() != null) {
            jpql.append(" AND ds.startsAt >= :startsAt");
        }
        if (specs.getSlotEndsAt() != null) {
            jpql.append(" AND ds.endsAt < :endsAt");
        }

        String q = StringUtils.trimToNull(specs.getSearchQuery());
        if (q != null && !q.isBlank()) {
            Long idQuery = ParseUtils.toLongOrNull(q);
            jpql.append(" AND (")
                    .append("LOWER(a.apptCode) LIKE LOWER(CONCAT('%', :q, '%')) ")
                    .append(" OR LOWER(a.apptUid) LIKE LOWER(CONCAT('%', :q, '%')) ")
                    .append(" OR LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%')) ")
                    .append(" OR LOWER(s.firstName) LIKE LOWER(CONCAT('%', :q, '%')) ")
                    .append(" OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', :q, '%')) ")
                    .append(" OR LOWER(s.phone) LIKE LOWER(CONCAT('%', :q, '%')) ");
            if (idQuery != null) {
                jpql.append(" OR a.apptId = :apptId ");
            }
            jpql.append(") ");
        }
    }

    private void queryApptsBindParams(jakarta.persistence.Query query, QueryApptsSpecs specs) {
        // TODO: Add after implementing proper branch/facility filtering
//        if (specs.getFacilityId() != null) query.setParameter("fid", specs.getFacilityId());
//        if (specs.getBranchId() != null) query.setParameter("bid", specs.getBranchId());
        if (specs.getDoctorId() != null) query.setParameter("doctorId", specs.getDoctorId());
        if (specs.getPatientId() != null) query.setParameter("patientId", specs.getPatientId());
        if (specs.getStatuses() != null && !specs.getStatuses().isEmpty()) query.setParameter("statuses", specs.getStatuses());
        if (specs.getPaymentStatuses() != null && !specs.getPaymentStatuses().isEmpty()) query.setParameter("paymentStatuses", specs.getPaymentStatuses());
        if (specs.getSlotStartsAt() != null) query.setParameter("startsAt", specs.getSlotStartsAt());
        if (specs.getSlotEndsAt() != null) query.setParameter("endsAt", specs.getSlotEndsAt());
        String q = StringUtils.trimToNull(specs.getSearchQuery());
        if (q != null && !q.isBlank()) {
            query.setParameter("q", q);
            Long idQuery = ParseUtils.toLongOrNull(q);
            if (idQuery != null) {
                query.setParameter("apptId", idQuery);
            }
        }
    }
}
