package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MedicalRecordsStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDerivedPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDerivedStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.QueryApptListReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.QueryApptListRes.ApptDerivedStatusCount;
import sentia.aryamba.clinic_mgmt.modules.appointments.projs.ApptListItemProj;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortDirection;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository implementation for querying appointments with advanced filtering.
 * Code Review: COMPLETED
 */
@Repository
@Slf4j
@RequiredArgsConstructor
public class QueryApptListRepoImpl implements QueryApptListRepo {

    private final EntityManager em;

    private static final String DATA_QUERY_TEMPLATE = """
            SELECT new sentia.aryamba.clinic_mgmt.modules.appointments.projs.ApptListItemProj(
                a.apptId, a.status, a.holdExpiresAt,
                a.isExpired, a.expiredAt,
                a.patientId, p.name, p.profilePictureUrl,
                a.doctorId, s.salutation, s.firstName, s.lastName, s.profilePictureUrl, d.speciality,
                ds.startsAt, ds.endsAt,
                pay.status, a.isFreeAppointment, pay.refundedAmount,
                a.hasMedicalRecordsToUpload,
                (EXISTS (SELECT 1 FROM PatientUploadedReport pur WHERE pur.appointmentId = a.apptId AND pur.isActive = true)),
                a.clinicalCategoryId, cc.name,
                a.apptTypeId, at.name,
                a.createdAt
            )
            FROM ApptEntity a
            LEFT JOIN PatientEntity p ON a.patientId = p.patientId
            LEFT JOIN DoctorEntity d ON a.doctorId = d.staffId
            LEFT JOIN StaffEntity s ON d.staffId = s.staffId
            LEFT JOIN DoctorSlotEntity ds ON a.slotId = ds.slotId
            LEFT JOIN ApptPaymentEntity pay ON a.apptPaymentId = pay.apptPaymentId
            LEFT JOIN ClinicalCategoryEntity cc ON a.clinicalCategoryId = cc.clinicalCategoryId
            LEFT JOIN AppointmentTypeMasterEntity at ON a.apptTypeId = at.id
            WHERE a.facilityId = :facilityId
            AND (s.accountSetupCompleted = true OR s.accountSetupCompleted IS NULL)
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
            LEFT JOIN ClinicalCategoryEntity cc ON a.clinicalCategoryId = cc.clinicalCategoryId
            LEFT JOIN AppointmentTypeMasterEntity at ON a.apptTypeId = at.id
            WHERE a.facilityId = :facilityId
            AND (s.accountSetupCompleted = true OR s.accountSetupCompleted IS NULL)
            ${additionalWhere}
            """;

    private static final String DEFAULT_ORDER_BY = "a.createdAt DESC, a.apptId DESC";

    //#region Query Fragments
    private static final String CREATED_FROM_FRAGMENT = " AND a.createdAt >= :createdFrom";
    private static final String CREATED_TO_FRAGMENT = " AND a.createdAt < :createdTo";

    // ID List filter fragments
    private static final String PATIENT_IDS_FRAGMENT = " AND a.patientId IN :patientIds";
    private static final String DOCTOR_IDS_FRAGMENT = " AND a.doctorId IN :doctorIds";
    private static final String CREATED_BY_IDS_FRAGMENT = " AND a.createdBy IN :createdByIds";
    private static final String CLINICAL_CATEGORY_IDS_FRAGMENT = " AND a.clinicalCategoryId IN :clinicalCategoryIds";
    private static final String APPT_TYPE_IDS_FRAGMENT = " AND a.apptTypeId IN :apptTypeIds";
    private static final String APPT_DATE_FROM_FRAGMENT = " AND a.apptDate >= :apptDateFrom";
    private static final String APPT_DATE_TO_FRAGMENT = " AND a.apptDate <= :apptDateTo";
    private static final String APPT_DATETIME_OVERLAP_FRAGMENT = " AND a.startsAt < :apptDateTimeTo AND a.endsAt > :apptDateTimeFrom";
    //#endregion

    @Override
    public PagedDbRes<ApptListItemProj> queryApptList(boolean isActorPatient, boolean isActorDoctor, Long facilityId, QueryApptListReq req) {
        Map<String, String> placeholders = buildPlaceholders(isActorPatient, isActorDoctor, req);
        Map<String, Object> queryParams = buildQueryParams(isActorPatient, isActorDoctor, facilityId, req);

        String dataQuery = StringSubstitutor.replace(DATA_QUERY_TEMPLATE, placeholders);
        String countQuery = StringSubstitutor.replace(COUNT_QUERY_TEMPLATE, placeholders);

        List<ApptListItemProj> results = executeDataQuery(dataQuery, queryParams, req);
        Long total = executeCountQuery(countQuery, queryParams);

        return new PagedDbRes<>(results, total);
    }

    // Sort columns whitelist
    private static final Map<String, String> SORT_COLUMNS = Map.ofEntries(
        Map.entry("patientName", "p.name"),
        Map.entry("doctorName", "s.firstName, s.lastName"),
        Map.entry("apptId", "a.apptId"),
        Map.entry("createdAt", "a.createdAt"),
        Map.entry("apptStartsAt", "ds.startsAt"),
        Map.entry("apptEndsAt", "ds.endsAt"),
        Map.entry("clinicalCategoryName", "cc.name"),
        Map.entry("apptTypeName", "at.name")
    );

    private Map<String, String> buildPlaceholders(boolean isActorPatient, boolean isActorDoctor, QueryApptListReq req) {
        Map<String, String> placeholders = new HashMap<>();

        // Handle sorting with multiple criteria
        if (req.getSortCriteria() != null && !req.getSortCriteria().isEmpty()) {
            String orderBy = buildOrderByClause(req.getSortCriteria());
            if (orderBy != null) {
                placeholders.put("orderBy", orderBy);
            } else {
                placeholders.put("orderBy", DEFAULT_ORDER_BY);
            }
        } else {
            placeholders.put("orderBy", DEFAULT_ORDER_BY);
        }

        StringBuilder additionalWhere = new StringBuilder();

        // Basic filters
        if (req.getCreatedFrom() != null) {
            additionalWhere.append(CREATED_FROM_FRAGMENT);
        }
        if (req.getCreatedTo() != null) {
            additionalWhere.append(CREATED_TO_FRAGMENT);
        }

        // ID List filters
        if (req.getPatientIds() != null && !req.getPatientIds().isEmpty()) {
            additionalWhere.append(PATIENT_IDS_FRAGMENT);
        }
        if (req.getDoctorIds() != null && !req.getDoctorIds().isEmpty()) {
            additionalWhere.append(DOCTOR_IDS_FRAGMENT);
        }
        if (req.getCreatedByIds() != null && !req.getCreatedByIds().isEmpty()) {
            additionalWhere.append(CREATED_BY_IDS_FRAGMENT);
        }
        if (req.getClinicalCategoryIds() != null && !req.getClinicalCategoryIds().isEmpty()) {
            additionalWhere.append(CLINICAL_CATEGORY_IDS_FRAGMENT);
        }
        if (req.getApptTypeIds() != null && !req.getApptTypeIds().isEmpty()) {
            additionalWhere.append(APPT_TYPE_IDS_FRAGMENT);
        }
        if (req.getApptDateFrom() != null) {
            additionalWhere.append(APPT_DATE_FROM_FRAGMENT);
        }
        if (req.getApptDateTo() != null) {
            additionalWhere.append(APPT_DATE_TO_FRAGMENT);
        }
        if (req.getApptDateTimeFrom() != null && req.getApptDateTimeTo() != null) {
            additionalWhere.append(APPT_DATETIME_OVERLAP_FRAGMENT);
        }

        // Search query (role-based)
        if (req.getQuery() != null && !req.getQuery().trim().isEmpty()) {
            String query = req.getQuery().trim();
            StringBuilder searchClause = new StringBuilder();
            searchClause.append(" AND (");

            boolean hasNumericQuery = query.matches("\\d+");

            if (hasNumericQuery) {
                searchClause.append("a.apptId = :queryId");
            }

            // Patient Actor: search in doctor name
            if (isActorPatient) {
                if (hasNumericQuery) searchClause.append(" OR ");
                searchClause.append("LOWER(s.firstName) LIKE :queryPattern");
                searchClause.append(" OR LOWER(s.lastName) LIKE :queryPattern");
            }
            // Doctor Actor: search in patient name only (not their own name)
            else if (isActorDoctor) {
                if (hasNumericQuery) searchClause.append(" OR ");
                searchClause.append("LOWER(p.name) LIKE :queryPattern");
            }
            // Other Staff (not doctors): search in both patient and doctor name
            else {
                if (hasNumericQuery) searchClause.append(" OR ");
                searchClause.append("LOWER(p.name) LIKE :queryPattern");
                searchClause.append(" OR LOWER(s.firstName) LIKE :queryPattern");
                searchClause.append(" OR LOWER(s.lastName) LIKE :queryPattern");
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

        // Medical Records Status filter
        String medicalRecordsFilter = buildMedicalRecordsStatusFilter(req.getMedicalRecordsStatuses());
        if (medicalRecordsFilter != null) {
            additionalWhere.append(medicalRecordsFilter);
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
                case CONFIRMED -> sb.append("(a.status = :confirmed AND (a.isExpired = false OR a.isExpired IS NULL))");
                case COMPLETED -> sb.append("a.status = :completed");
                case CANCELLED -> sb.append("a.status = :cancelled");
                case EXPIRED -> sb.append("(a.status = :confirmed AND a.isExpired = true)");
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

    private String buildMedicalRecordsStatusFilter(List<MedicalRecordsStatus> filters) {
        if (filters == null || filters.isEmpty()) {
            return null;
        }

        StringBuilder sb = new StringBuilder(" AND (");
        boolean first = true;

        for (MedicalRecordsStatus filter : filters) {
            if (!first) sb.append(" OR ");
            first = false;
            switch (filter) {
                case NO -> sb.append("(a.hasMedicalRecordsToUpload = false AND NOT EXISTS (SELECT 1 FROM PatientUploadedReport pur WHERE pur.appointmentId = a.apptId AND pur.isActive = true))");
                case UPLOADED -> sb.append("(EXISTS (SELECT 1 FROM PatientUploadedReport pur WHERE pur.appointmentId = a.apptId AND pur.isActive = true))");
                case PENDING -> sb.append("(a.hasMedicalRecordsToUpload = true AND NOT EXISTS (SELECT 1 FROM PatientUploadedReport pur WHERE pur.appointmentId = a.apptId AND pur.isActive = true))");
            }
        }
        sb.append(")");
        return sb.toString();
    }

    private String buildOrderByClause(List<SortCriteria> sortCriteriaList) {
        if (sortCriteriaList == null || sortCriteriaList.isEmpty()) {
            return null;
        }

        StringBuilder orderBy = new StringBuilder();
        boolean first = true;

        for (SortCriteria sortCriteria : sortCriteriaList) {
            if (sortCriteria.getField() == null || sortCriteria.getField().trim().isEmpty()) {
                continue;
            }

            String columnMapping = SORT_COLUMNS.get(sortCriteria.getField());
            if (columnMapping == null) {
                // Skip invalid sort fields (security)
                continue;
            }

            if (!first) {
                orderBy.append(", ");
            }
            first = false;

            orderBy.append(columnMapping);
            orderBy.append(" ");
            orderBy.append(sortCriteria.getDirection() != null ? sortCriteria.getDirection().name() : SortDirection.ASC.name());
        }

        return !orderBy.isEmpty() ? orderBy.toString() : null;
    }

    private Map<String, Object> buildQueryParams(boolean isActorPatient, boolean isActorDoctor, Long facilityId, QueryApptListReq req) {
        Map<String, Object> params = new HashMap<>();
        params.put("facilityId", facilityId);

        // Basic filter params
        if (req.getCreatedFrom() != null) {
            params.put("createdFrom", req.getCreatedFrom());
        }
        if (req.getCreatedTo() != null) {
            params.put("createdTo", req.getCreatedTo());
        }

        // ID List filter params
        if (req.getPatientIds() != null && !req.getPatientIds().isEmpty()) {
            params.put("patientIds", req.getPatientIds());
        }
        if (req.getDoctorIds() != null && !req.getDoctorIds().isEmpty()) {
            params.put("doctorIds", req.getDoctorIds());
        }
        if (req.getCreatedByIds() != null && !req.getCreatedByIds().isEmpty()) {
            params.put("createdByIds", req.getCreatedByIds());
        }
        if (req.getClinicalCategoryIds() != null && !req.getClinicalCategoryIds().isEmpty()) {
            params.put("clinicalCategoryIds", req.getClinicalCategoryIds());
        }
        if (req.getApptTypeIds() != null && !req.getApptTypeIds().isEmpty()) {
            params.put("apptTypeIds", req.getApptTypeIds());
        }
        if (req.getApptDateFrom() != null) {
            params.put("apptDateFrom", req.getApptDateFrom());
        }
        if (req.getApptDateTo() != null) {
            params.put("apptDateTo", req.getApptDateTo());
        }
        if (req.getApptDateTimeFrom() != null && req.getApptDateTimeTo() != null) {
            params.put("apptDateTimeFrom", req.getApptDateTimeFrom());
            params.put("apptDateTimeTo", req.getApptDateTimeTo());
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
            LEFT JOIN ClinicalCategoryEntity cc ON a.clinicalCategoryId = cc.clinicalCategoryId
            LEFT JOIN AppointmentTypeMasterEntity at ON a.apptTypeId = at.id
            WHERE a.facilityId = :facilityId
            AND (s.accountSetupCompleted = true OR s.accountSetupCompleted IS NULL)
            ${additionalWhere}
            ${statusCondition}
            """;

    @Override
    public ApptDerivedStatusCount getStatusCounts(boolean isActorPatient, boolean isActorDoctor, Long facilityId, QueryApptListReq req) {
        // Build base filters (excluding derived status and payment status filters)
        Map<String, String> basePlaceholders = buildBaseCountPlaceholders(isActorPatient, isActorDoctor, req);
        Map<String, Object> baseParams = buildBaseCountParams(isActorPatient, isActorDoctor, facilityId, req);

        LocalDateTime now = LocalDateTime.now();

        // Execute individual count queries for each derived status with only required params
        Long paymentPendingCount = executeStatusCountQuery(basePlaceholders, baseParams,
                "AND a.status = :statusParam AND a.holdExpiresAt > :now",
                Map.of("statusParam", ApptStatus.TENTATIVE, "now", now));

        Long reservationExpiredCount = executeStatusCountQuery(basePlaceholders, baseParams,
                "AND a.status = :statusParam AND a.holdExpiresAt < :now",
                Map.of("statusParam", ApptStatus.TENTATIVE, "now", now));

        Long confirmedCount = executeStatusCountQuery(basePlaceholders, baseParams,
                "AND a.status = :statusParam AND (a.isExpired = false OR a.isExpired IS NULL)",
                Map.of("statusParam", ApptStatus.CONFIRMED));

        Long completedCount = executeStatusCountQuery(basePlaceholders, baseParams,
                "AND a.status = :statusParam",
                Map.of("statusParam", ApptStatus.COMPLETED));

        Long cancelledCount = executeStatusCountQuery(basePlaceholders, baseParams,
                "AND a.status = :statusParam",
                Map.of("statusParam", ApptStatus.CANCELLED));

        Long expiredCount = executeStatusCountQuery(basePlaceholders, baseParams,
                "AND a.status = :statusParam AND a.isExpired = true",
                Map.of("statusParam", ApptStatus.CONFIRMED));

        return new ApptDerivedStatusCount(
                paymentPendingCount,
                reservationExpiredCount,
                confirmedCount,
                cancelledCount,
                completedCount,
                expiredCount
        );
    }

    private Map<String, String> buildBaseCountPlaceholders(boolean isActorPatient, boolean isActorDoctor, QueryApptListReq req) {
        Map<String, String> placeholders = new HashMap<>();

        StringBuilder additionalWhere = new StringBuilder();

        // Basic filters only (no derived status/payment status filters)
        if (req.getCreatedFrom() != null) {
            additionalWhere.append(CREATED_FROM_FRAGMENT);
        }
        if (req.getCreatedTo() != null) {
            additionalWhere.append(CREATED_TO_FRAGMENT);
        }

        // ID List filters
        if (req.getPatientIds() != null && !req.getPatientIds().isEmpty()) {
            additionalWhere.append(PATIENT_IDS_FRAGMENT);
        }
        if (req.getDoctorIds() != null && !req.getDoctorIds().isEmpty()) {
            additionalWhere.append(DOCTOR_IDS_FRAGMENT);
        }
        if (req.getCreatedByIds() != null && !req.getCreatedByIds().isEmpty()) {
            additionalWhere.append(CREATED_BY_IDS_FRAGMENT);
        }
        if (req.getClinicalCategoryIds() != null && !req.getClinicalCategoryIds().isEmpty()) {
            additionalWhere.append(CLINICAL_CATEGORY_IDS_FRAGMENT);
        }
        if (req.getApptTypeIds() != null && !req.getApptTypeIds().isEmpty()) {
            additionalWhere.append(APPT_TYPE_IDS_FRAGMENT);
        }
        if (req.getApptDateFrom() != null) {
            additionalWhere.append(APPT_DATE_FROM_FRAGMENT);
        }
        if (req.getApptDateTo() != null) {
            additionalWhere.append(APPT_DATE_TO_FRAGMENT);
        }
        if (req.getApptDateTimeFrom() != null && req.getApptDateTimeTo() != null) {
            additionalWhere.append(APPT_DATETIME_OVERLAP_FRAGMENT);
        }

        // Search query (role-based)
        if (req.getQuery() != null && !req.getQuery().trim().isEmpty()) {
            String query = req.getQuery().trim();
            StringBuilder searchClause = new StringBuilder();
            searchClause.append(" AND (");

            boolean hasNumericQuery = query.matches("\\d+");

            if (hasNumericQuery) {
                searchClause.append("a.apptId = :queryId");
            }

            // Patient Actor: search in doctor name
            if (isActorPatient) {
                if (hasNumericQuery) searchClause.append(" OR ");
                searchClause.append("LOWER(s.firstName) LIKE :queryPattern");
                searchClause.append(" OR LOWER(s.lastName) LIKE :queryPattern");
            }
            // Doctor Actor: search in patient name only (not their own name)
            else if (isActorDoctor) {
                if (hasNumericQuery) searchClause.append(" OR ");
                searchClause.append("LOWER(p.name) LIKE :queryPattern");
            }
            // Other Staff (not doctors): search in both patient and doctor name
            else {
                if (hasNumericQuery) searchClause.append(" OR ");
                searchClause.append("LOWER(p.name) LIKE :queryPattern");
                searchClause.append(" OR LOWER(s.firstName) LIKE :queryPattern");
                searchClause.append(" OR LOWER(s.lastName) LIKE :queryPattern");
            }

            searchClause.append(")");
            additionalWhere.append(searchClause.toString());
        }

        placeholders.put("additionalWhere", additionalWhere.toString());
        return placeholders;
    }

    private Map<String, Object> buildBaseCountParams(boolean isActorPatient, boolean isActorDoctor, Long facilityId, QueryApptListReq req) {
        Map<String, Object> params = new HashMap<>();
        params.put("facilityId", facilityId);

        // Basic filter params only
        if (req.getCreatedFrom() != null) {
            params.put("createdFrom", req.getCreatedFrom());
        }
        if (req.getCreatedTo() != null) {
            params.put("createdTo", req.getCreatedTo());
        }

        // ID List filter params
        if (req.getPatientIds() != null && !req.getPatientIds().isEmpty()) {
            params.put("patientIds", req.getPatientIds());
        }
        if (req.getDoctorIds() != null && !req.getDoctorIds().isEmpty()) {
            params.put("doctorIds", req.getDoctorIds());
        }
        if (req.getCreatedByIds() != null && !req.getCreatedByIds().isEmpty()) {
            params.put("createdByIds", req.getCreatedByIds());
        }
        if (req.getClinicalCategoryIds() != null && !req.getClinicalCategoryIds().isEmpty()) {
            params.put("clinicalCategoryIds", req.getClinicalCategoryIds());
        }
        if (req.getApptTypeIds() != null && !req.getApptTypeIds().isEmpty()) {
            params.put("apptTypeIds", req.getApptTypeIds());
        }
        if (req.getApptDateFrom() != null) {
            params.put("apptDateFrom", req.getApptDateFrom());
        }
        if (req.getApptDateTo() != null) {
            params.put("apptDateTo", req.getApptDateTo());
        }
        if (req.getApptDateTimeFrom() != null && req.getApptDateTimeTo() != null) {
            params.put("apptDateTimeFrom", req.getApptDateTimeFrom());
            params.put("apptDateTimeTo", req.getApptDateTimeTo());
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

