package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDerivedPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDerivedStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.QueryApptListReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.QueryApptListRes.ApptDerivedStatusCount;
import sentia.aryamba.clinic_mgmt.modules.appointments.projs.ApptListItemProj;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository implementation for querying appointments with advanced filtering.
 */
@Repository
@Slf4j
public class QueryApptListRepoImpl implements QueryApptListRepo {

    @PersistenceContext
    private EntityManager em;

    private static final String DATA_QUERY_TEMPLATE = """
            SELECT new sentia.aryamba.clinic_mgmt.modules.appointments.projs.ApptListItemProj(
                a.apptId, a.status, a.holdExpiresAt,
                a.patientId, p.name, p.profilePictureUrl,
                a.doctorId, s.salutation, s.firstName, s.lastName, s.profilePictureUrl, d.speciality,
                ds.startsAt, ds.endsAt,
                pay.status, a.isFreeAppointment, pay.refundedAmount,
                a.hasMedicalRecordsToUpload, a.isMedicalRecordsUploaded,
                a.createdAt
            )
            FROM ApptEntity a
            LEFT JOIN PatientEntity p ON a.patientId = p.patientId
            LEFT JOIN DoctorEntity d ON a.doctorId = d.staffId
            LEFT JOIN StaffEntity s ON d.staffId = s.staffId
            LEFT JOIN DoctorSlotEntity ds ON a.slotId = ds.slotId
            LEFT JOIN ApptPaymentEntity pay ON a.apptPaymentId = pay.apptPaymentId
            WHERE a.facilityId = :facilityId
            ${additionalWhere}
            ORDER BY ${orderBy}
            """;

    private static final String COUNT_QUERY_TEMPLATE = """
            SELECT COUNT(a.apptId)
            FROM ApptEntity a
            LEFT JOIN PatientEntity p ON a.patientId = p.patientId
            LEFT JOIN DoctorEntity d ON a.doctorId = d.staffId
            LEFT JOIN StaffEntity s ON d.staffId = s.staffId
            LEFT JOIN DoctorSlotEntity ds ON a.slotId = ds.slotId
            LEFT JOIN ApptPaymentEntity pay ON a.apptPaymentId = pay.apptPaymentId
            WHERE a.facilityId = :facilityId
            ${additionalWhere}
            """;

    private static final String DEFAULT_ORDER_BY = "a.createdAt DESC, a.apptId DESC";

    //#region Query Fragments
    private static final String PATIENT_ID_FRAGMENT = " AND a.patientId = :patientId";
    private static final String DOCTOR_ID_FRAGMENT = " AND a.doctorId = :doctorId";
    private static final String CREATED_BY_ID_FRAGMENT = " AND a.createdBy = :createdById";
    private static final String STARTS_AT_FRAGMENT = " AND ds.startsAt >= :startsAt";
    private static final String ENDS_AT_FRAGMENT = " AND ds.endsAt < :endsAt";
    private static final String CREATED_FROM_FRAGMENT = " AND a.createdAt >= :createdFrom";
    private static final String CREATED_TO_FRAGMENT = " AND a.createdAt < :createdTo";
    //#endregion

    @Override
    public PagedDbRes<ApptListItemProj> queryApptList(Long facilityId, QueryApptListReq req, boolean includeDoctorSearch) {
        Map<String, String> placeholders = buildPlaceholders(req, includeDoctorSearch);
        Map<String, Object> queryParams = buildQueryParams(facilityId, req, includeDoctorSearch);

        String dataQuery = StringSubstitutor.replace(DATA_QUERY_TEMPLATE, placeholders);
        String countQuery = StringSubstitutor.replace(COUNT_QUERY_TEMPLATE, placeholders);

        List<ApptListItemProj> results = executeDataQuery(dataQuery, queryParams, req);
        Long total = executeCountQuery(countQuery, queryParams);

        return new PagedDbRes<>(results, total);
    }

    private Map<String, String> buildPlaceholders(QueryApptListReq req, boolean includeDoctorSearch) {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("orderBy", DEFAULT_ORDER_BY);

        StringBuilder additionalWhere = new StringBuilder();

        // Basic filters
        if (req.getPatientId() != null) {
            additionalWhere.append(PATIENT_ID_FRAGMENT);
        }
        if (req.getDoctorId() != null) {
            additionalWhere.append(DOCTOR_ID_FRAGMENT);
        }
        if (req.getCreatedById() != null) {
            additionalWhere.append(CREATED_BY_ID_FRAGMENT);
        }
        if (req.getStartsAt() != null) {
            additionalWhere.append(STARTS_AT_FRAGMENT);
        }
        if (req.getEndsAt() != null) {
            additionalWhere.append(ENDS_AT_FRAGMENT);
        }
        if (req.getCreatedFrom() != null) {
            additionalWhere.append(CREATED_FROM_FRAGMENT);
        }
        if (req.getCreatedTo() != null) {
            additionalWhere.append(CREATED_TO_FRAGMENT);
        }

        // Search query
        if (req.getQuery() != null && !req.getQuery().trim().isEmpty()) {
            String query = req.getQuery().trim();
            StringBuilder searchClause = new StringBuilder();
            searchClause.append(" AND (");
            searchClause.append("LOWER(p.name) LIKE :queryPattern");

            if (includeDoctorSearch) {
                searchClause.append(" OR LOWER(s.firstName) LIKE :queryPattern");
                searchClause.append(" OR LOWER(s.lastName) LIKE :queryPattern");
            }

            if (query.matches("\\d+")) {
                searchClause.append(" OR p.patientId = :queryId");
            }

            searchClause.append(")");
            additionalWhere.append(searchClause.toString());
        }

        // ApptDerivedStatus filters
        String statusFilter = buildDerivedStatusFilter(req.getDerivedStatuses());
        if (statusFilter != null) {
            additionalWhere.append(statusFilter);
        }

        // ApptDerivedPaymentStatus filters
        String paymentFilter = buildDerivedPaymentStatusFilter(req.getDerivedPaymentStatuses());
        if (paymentFilter != null) {
            additionalWhere.append(paymentFilter);
        }

        placeholders.put("additionalWhere", additionalWhere.toString());
        return placeholders;
    }

    private String buildDerivedStatusFilter(List<ApptDerivedStatus> filters) {
        if (filters == null || filters.isEmpty()) {
            return null;
        }

        StringBuilder sb = new StringBuilder();
        sb.append(" AND (");
        boolean first = true;

        for (ApptDerivedStatus filter : filters) {
            if (!first) sb.append(" OR ");
            first = false;

            switch (filter) {
                case PAYMENT_PENDING -> sb.append("(a.status = :tentative AND a.holdExpiresAt > :now)");
                case RESERVATION_EXPIRED -> sb.append("(a.status = :tentative AND a.holdExpiresAt < :now)");
                case CONFIRMED -> sb.append("a.status = :confirmed");
                case COMPLETED -> sb.append("a.status = :completed");
                case CANCELLED -> sb.append("a.status = :cancelled");
            }
        }
        sb.append(")");
        return sb.toString();
    }

    private String buildDerivedPaymentStatusFilter(List<ApptDerivedPaymentStatus> filters) {
        if (filters == null || filters.isEmpty()) {
            return null;
        }

        StringBuilder sb = new StringBuilder();
        sb.append(" AND (");
        boolean first = true;

        for (ApptDerivedPaymentStatus filter : filters) {
            if (!first) sb.append(" OR ");
            first = false;
            switch (filter) {
                case NO_CHARGE -> sb.append("a.isFreeAppointment = true");
                case PENDING -> sb.append("(pay.status = :payPending AND a.holdExpiresAt > :now)");
                case RESERVATION_EXPIRED -> sb.append("(pay.status = :payPending AND a.holdExpiresAt < :now)");
                case PAID -> sb.append("(pay.status = :paySuccess AND (pay.refundedAmount IS NULL OR pay.refundedAmount = 0))");
                case CANCELLED -> sb.append("pay.status = :payCancelled");
                case REFUNDED -> sb.append("(pay.status = :paySuccess AND pay.refundedAmount IS NOT NULL AND pay.refundedAmount > 0)");
            }
        }
        sb.append(")");
        return sb.toString();
    }

    private Map<String, Object> buildQueryParams(Long facilityId, QueryApptListReq req, boolean includeDoctorSearch) {
        Map<String, Object> params = new HashMap<>();
        params.put("facilityId", facilityId);

        // Basic filter params
        if (req.getPatientId() != null) {
            params.put("patientId", req.getPatientId());
        }
        if (req.getDoctorId() != null) {
            params.put("doctorId", req.getDoctorId());
        }
        if (req.getCreatedById() != null) {
            params.put("createdById", req.getCreatedById().toString());
        }
        if (req.getStartsAt() != null) {
            params.put("startsAt", req.getStartsAt());
        }
        if (req.getEndsAt() != null) {
            params.put("endsAt", req.getEndsAt());
        }
        if (req.getCreatedFrom() != null) {
            params.put("createdFrom", req.getCreatedFrom());
        }
        if (req.getCreatedTo() != null) {
            params.put("createdTo", req.getCreatedTo());
        }

        if (req.getQuery() != null && !req.getQuery().trim().isEmpty()) {
            String q = req.getQuery().trim();
            params.put("queryPattern", "%" + q.toLowerCase() + "%");
            if (q.matches("\\d+")) {
                params.put("queryId", Long.parseLong(q));
            }
        }

        // Status enum params (needed if filters use them)
        boolean needsStatusParams = hasDerivedStatusFilters(req.getDerivedStatuses()) ||
                                    hasDerivedPaymentStatusFilters(req.getDerivedPaymentStatuses());
        if (needsStatusParams) {
            params.put("now", LocalDateTime.now());
            params.put("tentative", ApptStatus.TENTATIVE);
            params.put("confirmed", ApptStatus.CONFIRMED);
            params.put("completed", ApptStatus.COMPLETED);
            params.put("cancelled", ApptStatus.CANCELLED);
            params.put("payPending", ApptPaymentStatus.PENDING);
            params.put("paySuccess", ApptPaymentStatus.SUCCESS);
            params.put("payCancelled", ApptPaymentStatus.CANCELLED);
        }

        return params;
    }

    private boolean hasDerivedStatusFilters(List<ApptDerivedStatus> filters) {
        return filters != null && !filters.isEmpty();
    }

    private boolean hasDerivedPaymentStatusFilters(List<ApptDerivedPaymentStatus> filters) {
        return filters != null && !filters.isEmpty();
    }

    private List<ApptListItemProj> executeDataQuery(String jpql, Map<String, Object> params, QueryApptListReq req) {
        TypedQuery<ApptListItemProj> query = em.createQuery(jpql, ApptListItemProj.class);
        setQueryParams(query, params);
        query.setFirstResult(req.getPageNumber() * req.getPageSize());
        query.setMaxResults(req.getPageSize());
        return query.getResultList();
    }

    private Long executeCountQuery(String jpql, Map<String, Object> params) {
        TypedQuery<Long> query = em.createQuery(jpql, Long.class);
        setQueryParams(query, params);
        return query.getSingleResult();
    }

    private void setQueryParams(TypedQuery<?> query, Map<String, Object> params) {
        for (jakarta.persistence.Parameter<?> param : query.getParameters()) {
            if (param.getName() != null && params.containsKey(param.getName())) {
                query.setParameter(param.getName(), params.get(param.getName()));
            }
        }
    }

    //#region Status Counts Implementation

    private static final String STATUS_COUNT_BASE_TEMPLATE = """
            SELECT COUNT(a.apptId)
            FROM ApptEntity a
            LEFT JOIN PatientEntity p ON a.patientId = p.patientId
            LEFT JOIN DoctorEntity d ON a.doctorId = d.staffId
            LEFT JOIN StaffEntity s ON d.staffId = s.staffId
            LEFT JOIN DoctorSlotEntity ds ON a.slotId = ds.slotId
            WHERE a.facilityId = :facilityId
            ${additionalWhere}
            ${statusCondition}
            """;

    @Override
    public ApptDerivedStatusCount getStatusCounts(Long facilityId, QueryApptListReq req, boolean includeDoctorSearch) {
        // Build base filters (excluding derived status and payment status filters)
        Map<String, String> basePlaceholders = buildBaseCountPlaceholders(req, includeDoctorSearch);
        Map<String, Object> baseParams = buildBaseCountParams(facilityId, req, includeDoctorSearch);

        LocalDateTime now = LocalDateTime.now();

        // Execute individual count queries for each derived status with only required params
        Long paymentPendingCount = executeStatusCountQuery(basePlaceholders, baseParams,
                "AND a.status = :statusParam AND a.holdExpiresAt > :now",
                Map.of("statusParam", ApptStatus.TENTATIVE, "now", now));

        Long reservationExpiredCount = executeStatusCountQuery(basePlaceholders, baseParams,
                "AND a.status = :statusParam AND a.holdExpiresAt < :now",
                Map.of("statusParam", ApptStatus.TENTATIVE, "now", now));

        Long confirmedCount = executeStatusCountQuery(basePlaceholders, baseParams,
                "AND a.status = :statusParam",
                Map.of("statusParam", ApptStatus.CONFIRMED));

        Long completedCount = executeStatusCountQuery(basePlaceholders, baseParams,
                "AND a.status = :statusParam",
                Map.of("statusParam", ApptStatus.COMPLETED));

        Long cancelledCount = executeStatusCountQuery(basePlaceholders, baseParams,
                "AND a.status = :statusParam",
                Map.of("statusParam", ApptStatus.CANCELLED));

        return new ApptDerivedStatusCount(
                paymentPendingCount,
                reservationExpiredCount,
                confirmedCount,
                cancelledCount,
                completedCount
        );
    }

    private Map<String, String> buildBaseCountPlaceholders(QueryApptListReq req, boolean includeDoctorSearch) {
        Map<String, String> placeholders = new HashMap<>();

        StringBuilder additionalWhere = new StringBuilder();

        // Basic filters only (no derived status/payment status filters)
        if (req.getPatientId() != null) {
            additionalWhere.append(PATIENT_ID_FRAGMENT);
        }
        if (req.getDoctorId() != null) {
            additionalWhere.append(DOCTOR_ID_FRAGMENT);
        }
        if (req.getCreatedById() != null) {
            additionalWhere.append(CREATED_BY_ID_FRAGMENT);
        }
        if (req.getStartsAt() != null) {
            additionalWhere.append(STARTS_AT_FRAGMENT);
        }
        if (req.getEndsAt() != null) {
            additionalWhere.append(ENDS_AT_FRAGMENT);
        }
        if (req.getCreatedFrom() != null) {
            additionalWhere.append(CREATED_FROM_FRAGMENT);
        }
        if (req.getCreatedTo() != null) {
            additionalWhere.append(CREATED_TO_FRAGMENT);
        }

        // Search query
        if (req.getQuery() != null && !req.getQuery().trim().isEmpty()) {
            String query = req.getQuery().trim();
            StringBuilder searchClause = new StringBuilder();
            searchClause.append(" AND (");
            searchClause.append("LOWER(p.name) LIKE :queryPattern");

            if (includeDoctorSearch) {
                searchClause.append(" OR LOWER(s.firstName) LIKE :queryPattern");
                searchClause.append(" OR LOWER(s.lastName) LIKE :queryPattern");
            }

            if (query.matches("\\d+")) {
                searchClause.append(" OR p.patientId = :queryId");
            }

            searchClause.append(")");
            additionalWhere.append(searchClause.toString());
        }

        placeholders.put("additionalWhere", additionalWhere.toString());
        return placeholders;
    }

    private Map<String, Object> buildBaseCountParams(Long facilityId, QueryApptListReq req, boolean includeDoctorSearch) {
        Map<String, Object> params = new HashMap<>();
        params.put("facilityId", facilityId);

        // Basic filter params only
        if (req.getPatientId() != null) {
            params.put("patientId", req.getPatientId());
        }
        if (req.getDoctorId() != null) {
            params.put("doctorId", req.getDoctorId());
        }
        if (req.getCreatedById() != null) {
            params.put("createdById", req.getCreatedById().toString());
        }
        if (req.getStartsAt() != null) {
            params.put("startsAt", req.getStartsAt());
        }
        if (req.getEndsAt() != null) {
            params.put("endsAt", req.getEndsAt());
        }
        if (req.getCreatedFrom() != null) {
            params.put("createdFrom", req.getCreatedFrom());
        }
        if (req.getCreatedTo() != null) {
            params.put("createdTo", req.getCreatedTo());
        }

        if (req.getQuery() != null && !req.getQuery().trim().isEmpty()) {
            String q = req.getQuery().trim();
            params.put("queryPattern", "%" + q.toLowerCase() + "%");
            if (q.matches("\\d+")) {
                params.put("queryId", Long.parseLong(q));
            }
        }

        return params;
    }

    private Long executeStatusCountQuery(Map<String, String> basePlaceholders, Map<String, Object> baseParams, 
                                          String statusCondition, Map<String, Object> statusParams) {
        Map<String, String> placeholders = new HashMap<>(basePlaceholders);
        placeholders.put("statusCondition", statusCondition);

        // Merge base params with status-specific params
        Map<String, Object> allParams = new HashMap<>(baseParams);
        allParams.putAll(statusParams);

        String jpql = StringSubstitutor.replace(STATUS_COUNT_BASE_TEMPLATE, placeholders);
        return executeCountQuery(jpql, allParams);
    }

    //#endregion
}

