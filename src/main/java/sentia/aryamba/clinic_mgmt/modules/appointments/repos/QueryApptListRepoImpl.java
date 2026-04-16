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
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptListQueryCriteria;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDerivedPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDerivedStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.QueryApptListRes.ApptDerivedStatusCount;
import sentia.aryamba.clinic_mgmt.modules.appointments.projs.ApptListItemProj;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortDirection;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Repository implementation for querying appointments with advanced filtering.
 * Code Review: COMPLETED
 */
@Repository
@Slf4j
@RequiredArgsConstructor
public class QueryApptListRepoImpl implements QueryApptListRepo {

    private final EntityManager em;

    private static final Pattern SALUTATION_PATTERN = Pattern.compile("^([A-Za-z]+)\\.?\\s+(.+)$");

    private static final String DATA_QUERY_TEMPLATE = """
            SELECT new sentia.aryamba.clinic_mgmt.modules.appointments.projs.ApptListItemProj(
                a.apptId, a.status, a.holdExpiresAt,
                a.isExpired, a.expiredAt,
                a.patientId, p.name, p.salutation, p.profilePictureUrl,
                a.doctorId, s.salutation, s.firstName, s.lastName, s.profilePictureUrl, d.speciality,
                ds.startsAt, ds.endsAt,
                pay.status, a.isFreeAppointment, pay.refundedAmount,
                a.hasMedicalRecordsToUpload,
                (EXISTS (SELECT 1 FROM PatientUploadedReport pur WHERE pur.appointmentId = a.apptId AND pur.isActive = true)),
                a.clinicalCategoryId, cc.name,
                a.apptTypeId, at.name,
                canc.apptCancellationReasonCode,
                canc.cancellationReason,
                canc.cancelledAt,
                canc.isSystemInitiated,
                canc.cancelledBy,
                canc.cancelledByUserType,
                CAST(CASE
                    WHEN canc.cancelledByUserType = sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType.STAFF
                        THEN CONCAT_WS(' ', cancelStaff.salutation, cancelStaff.firstName, cancelStaff.lastName)
                    WHEN canc.cancelledByUserType = sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType.PATIENT
                        THEN CONCAT_WS(' ', cancelPatient.salutation, cancelPatient.name)
                    ELSE NULL
                END as string),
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
            LEFT JOIN ApptCancellationEntity canc ON canc.apptId = a.apptId
            LEFT JOIN StaffEntity cancelStaff ON (
                canc.cancelledByUserType = sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType.STAFF
                AND canc.cancelledBy = CAST(cancelStaff.staffId as string)
            )
            LEFT JOIN PatientEntity cancelPatient ON (
                canc.cancelledByUserType = sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType.PATIENT
                AND canc.cancelledBy = cancelPatient.patientId
            )
            WHERE a.facilityId = :facilityId
            ${additionalWhere}
            ORDER BY ${orderBy}
            """;

    private static final String COUNT_QUERY_TEMPLATE = """
            SELECT COUNT(DISTINCT a.apptId)
            FROM ApptEntity a
            LEFT JOIN PatientEntity p ON a.patientId = p.patientId
            LEFT JOIN DoctorEntity d ON a.doctorId = d.staffId
            LEFT JOIN StaffEntity s ON d.staffId = s.staffId
            LEFT JOIN DoctorSlotEntity ds ON a.slotId = ds.slotId
            LEFT JOIN ApptPaymentEntity pay ON a.apptPaymentId = pay.apptPaymentId
            LEFT JOIN ClinicalCategoryEntity cc ON a.clinicalCategoryId = cc.clinicalCategoryId
            LEFT JOIN AppointmentTypeMasterEntity at ON a.apptTypeId = at.id
            LEFT JOIN ApptCancellationEntity canc ON canc.apptId = a.apptId
            WHERE a.facilityId = :facilityId
            ${additionalWhere}
            """;

    private static final String DEFAULT_ORDER_BY = "a.createdAt DESC, a.apptId DESC";

    //#region Query Fragments
    private static final String CREATED_DATETIME_FROM_INCLUSIVE_FRAGMENT = " AND a.createdAt >= :createdDateTimeFromInclusive";
    private static final String CREATED_DATETIME_TO_EXCLUSIVE_FRAGMENT   = " AND a.createdAt < :createdDateTimeToExclusive";
    private static final String PATIENT_IDS_FRAGMENT          = " AND a.patientId IN :patientIds";
    private static final String DOCTOR_IDS_FRAGMENT           = " AND a.doctorId IN :doctorIds";
    private static final String CREATED_BY_IDS_FRAGMENT       = " AND a.createdBy IN :createdByIds";
    private static final String CLINICAL_CATEGORY_IDS_FRAGMENT = " AND a.clinicalCategoryId IN :clinicalCategoryIds";
    private static final String APPT_TYPE_IDS_FRAGMENT        = " AND a.apptTypeId IN :apptTypeIds";
    private static final String APPT_DATE_FROM_INCLUSIVE_FRAGMENT        = " AND a.apptDate >= :apptDateFromInclusive";
    private static final String APPT_DATE_TO_INCLUSIVE_FRAGMENT          = " AND a.apptDate <= :apptDateToInclusive";
    private static final String APPT_DATETIME_FROM_INCLUSIVE_FRAGMENT    = " AND a.endsAt > :apptDateTimeFromInclusive";
    private static final String APPT_DATETIME_TO_EXCLUSIVE_FRAGMENT      = " AND a.startsAt < :apptDateTimeToExclusive";
    private static final String APPT_DATETIME_BOUNDED_FRAGMENT           = " AND a.startsAt < :apptDateTimeToExclusive AND a.endsAt > :apptDateTimeFromInclusive";
    //#endregion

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

    //#region Search helpers

    /**
     * Builds the JPQL search fragment for the AND (...) block.
     *
     * Role-based scope:
     *   isActorPatient  → search doctor fields only
     *   isActorDoctor   → search patient fields only
     *   other staff     → search both
     *
     * Supports:
     *   - Appointment ID with or without '#'  (#12345 / 12345)
     *   - Patient ID with or without '#'      (#WMN1234 / WMN1234)
     *   - Doctor ID (numeric) with or without '#'
     *   - Patient/doctor email and phone
     *   - Salutation-aware name search        (Dr Rahul / Dr. Rahul Sharma / Ms Sanjana)
     */
    private String buildSearchFragment(boolean isActorPatient, boolean isActorDoctor, String rawQuery) {
        String query = rawQuery.trim();
        String stripped = query.startsWith("#") ? query.substring(1) : query;
        boolean isNumericId = stripped.matches("\\d+");

        Matcher salutationMatcher = SALUTATION_PATTERN.matcher(query);
        boolean hasSalutation = salutationMatcher.matches();

        boolean searchPatient = isActorDoctor  || (!isActorPatient && !isActorDoctor);
        boolean searchDoctor  = isActorPatient || (!isActorPatient && !isActorDoctor);

        List<String> conditions = new ArrayList<>();

        // Appointment ID — numeric only (Long), stripped of '#'
        if (isNumericId) {
            conditions.add("a.apptId = :apptId");
        }

        // --- Patient fields ---
        if (searchPatient) {
            conditions.add("LOWER(p.name) LIKE :queryPattern");
            conditions.add("LOWER(p.email) LIKE :queryPattern");
            conditions.add("p.phone LIKE :queryPattern");
            conditions.add("p.patientId = :patientId");   // String ID, always add (handles WMN1234 / #WMN1234)
            if (hasSalutation) {
                conditions.add("""
                        (LOWER(p.salutation) = :detectedSalutation\s
                         AND LOWER(p.name) LIKE :nameAfterSalutationLike)""");
            }
        }

        // --- Doctor / Staff fields ---
        if (searchDoctor) {
            conditions.add("LOWER(s.firstName) LIKE :queryPattern");
            conditions.add("LOWER(s.lastName) LIKE :queryPattern");
            conditions.add("LOWER(CONCAT(s.firstName, ' ', s.lastName)) LIKE :queryPattern");
            conditions.add("LOWER(s.email) LIKE :queryPattern");
            conditions.add("s.phone LIKE :queryPattern");
            if (isNumericId) {
                conditions.add("s.staffId = :doctorId");  // Long ID, only when numeric
            }
            if (hasSalutation) {
                conditions.add("""
                        (LOWER(s.salutation) = :detectedSalutation\s
                         AND (LOWER(s.firstName) LIKE :nameAfterSalutationLike\s
                              OR LOWER(s.lastName) LIKE :nameAfterSalutationLike\s
                              OR LOWER(CONCAT(s.firstName, ' ', s.lastName)) LIKE :nameAfterSalutationLike))""");
            }
        }

        return " AND (" + String.join(" OR ", conditions) + ")";
    }

    /**
     * Adds all search-related query params that correspond to the fragment built by buildSearchFragment.
     */
    private void addSearchParams(Map<String, Object> params,
                                 boolean isActorPatient, boolean isActorDoctor,
                                 String rawQuery) {
        String query = rawQuery.trim();
        String stripped = query.startsWith("#") ? query.substring(1) : query;
        boolean isNumericId = stripped.matches("\\d+");

        boolean searchPatient = isActorDoctor  || (!isActorPatient && !isActorDoctor);
        boolean searchDoctor  = isActorPatient || (!isActorPatient && !isActorDoctor);

        params.put("queryPattern", "%" + query.toLowerCase() + "%");

        if (isNumericId) {
            long numericId = Long.parseLong(stripped);
            params.put("apptId", numericId);
            if (searchDoctor) {
                params.put("doctorId", numericId);
            }
        }

        if (searchPatient) {
            params.put("patientId", stripped);  // String, stripped of '#'
        }

        Matcher salutationMatcher = SALUTATION_PATTERN.matcher(query);
        if (salutationMatcher.matches()) {
            params.put("detectedSalutation", salutationMatcher.group(1).trim().toLowerCase());
            params.put("nameAfterSalutationLike", "%" + salutationMatcher.group(2).trim().toLowerCase() + "%");
        }
    }

    //#endregion

    //#region Common filter clause builder (shared by queryApptList and getStatusCounts)

    private void appendCommonFilters(StringBuilder additionalWhere, ApptListQueryCriteria criteria) {
        if (criteria.createdDateTimeFromInclusive() != null) additionalWhere.append(CREATED_DATETIME_FROM_INCLUSIVE_FRAGMENT);
        if (criteria.createdDateTimeToExclusive() != null)   additionalWhere.append(CREATED_DATETIME_TO_EXCLUSIVE_FRAGMENT);

        if (criteria.patientIds() != null && !criteria.patientIds().isEmpty())
            additionalWhere.append(PATIENT_IDS_FRAGMENT);
        if (criteria.doctorIds() != null && !criteria.doctorIds().isEmpty())
            additionalWhere.append(DOCTOR_IDS_FRAGMENT);
        if (criteria.createdByIds() != null && !criteria.createdByIds().isEmpty())
            additionalWhere.append(CREATED_BY_IDS_FRAGMENT);
        if (criteria.clinicalCategoryIds() != null && !criteria.clinicalCategoryIds().isEmpty())
            additionalWhere.append(CLINICAL_CATEGORY_IDS_FRAGMENT);
        if (criteria.apptTypeIds() != null && !criteria.apptTypeIds().isEmpty())
            additionalWhere.append(APPT_TYPE_IDS_FRAGMENT);
        if (criteria.apptDateFromInclusive() != null)        additionalWhere.append(APPT_DATE_FROM_INCLUSIVE_FRAGMENT);
        if (criteria.apptDateToInclusive() != null)          additionalWhere.append(APPT_DATE_TO_INCLUSIVE_FRAGMENT);
        if (criteria.apptDateTimeFromInclusive() != null && criteria.apptDateTimeToExclusive() != null) {
            additionalWhere.append(APPT_DATETIME_BOUNDED_FRAGMENT);
        } else if (criteria.apptDateTimeFromInclusive() != null) {
            additionalWhere.append(APPT_DATETIME_FROM_INCLUSIVE_FRAGMENT);
        } else if (criteria.apptDateTimeToExclusive() != null) {
            additionalWhere.append(APPT_DATETIME_TO_EXCLUSIVE_FRAGMENT);
        }
    }

    private void addCommonFilterParams(Map<String, Object> params, Long facilityId, ApptListQueryCriteria criteria) {
        params.put("facilityId", facilityId);

        if (criteria.createdDateTimeFromInclusive() != null) params.put("createdDateTimeFromInclusive", criteria.createdDateTimeFromInclusive());
        if (criteria.createdDateTimeToExclusive() != null)   params.put("createdDateTimeToExclusive", criteria.createdDateTimeToExclusive());

        if (criteria.patientIds() != null && !criteria.patientIds().isEmpty())
            params.put("patientIds", criteria.patientIds());
        if (criteria.doctorIds() != null && !criteria.doctorIds().isEmpty())
            params.put("doctorIds", criteria.doctorIds());
        if (criteria.createdByIds() != null && !criteria.createdByIds().isEmpty())
            params.put("createdByIds", criteria.createdByIds());
        if (criteria.clinicalCategoryIds() != null && !criteria.clinicalCategoryIds().isEmpty())
            params.put("clinicalCategoryIds", criteria.clinicalCategoryIds());
        if (criteria.apptTypeIds() != null && !criteria.apptTypeIds().isEmpty())
            params.put("apptTypeIds", criteria.apptTypeIds());
        if (criteria.apptDateFromInclusive() != null)        params.put("apptDateFromInclusive", criteria.apptDateFromInclusive());
        if (criteria.apptDateToInclusive() != null)          params.put("apptDateToInclusive", criteria.apptDateToInclusive());
        if (criteria.apptDateTimeFromInclusive() != null) {
            params.put("apptDateTimeFromInclusive", criteria.apptDateTimeFromInclusive());
        }
        if (criteria.apptDateTimeToExclusive() != null) {
            params.put("apptDateTimeToExclusive", criteria.apptDateTimeToExclusive());
        }
    }

    //#endregion

    @Override
    public PagedDbRes<ApptListItemProj> queryApptList(boolean isActorPatient, boolean isActorDoctor, Long facilityId, ApptListQueryCriteria criteria) {
        Map<String, String> placeholders = buildPlaceholders(isActorPatient, isActorDoctor, criteria);
        Map<String, Object> queryParams  = buildQueryParams(isActorPatient, isActorDoctor, facilityId, criteria);

        String dataQuery  = StringSubstitutor.replace(DATA_QUERY_TEMPLATE, placeholders);
        String countQuery = StringSubstitutor.replace(COUNT_QUERY_TEMPLATE, placeholders);

        List<ApptListItemProj> results = executeDataQuery(dataQuery, queryParams, criteria);
        Long total = executeCountQuery(countQuery, queryParams);

        return new PagedDbRes<>(results, total);
    }

    private Map<String, String> buildPlaceholders(boolean isActorPatient, boolean isActorDoctor, ApptListQueryCriteria criteria) {
        Map<String, String> placeholders = new HashMap<>();

        // Sort
        String orderBy = (criteria.sortCriteria() != null && !criteria.sortCriteria().isEmpty())
                ? buildOrderByClause(criteria.sortCriteria())
                : null;
        placeholders.put("orderBy", orderBy != null ? orderBy : DEFAULT_ORDER_BY);

        // WHERE
        StringBuilder additionalWhere = new StringBuilder();
        appendCommonFilters(additionalWhere, criteria);

        if (criteria.query() != null && !criteria.query().trim().isEmpty()) {
            additionalWhere.append(buildSearchFragment(isActorPatient, isActorDoctor, criteria.query()));
        }

        String statusFilter  = buildDerivedStatusFilter(criteria.derivedStatuses());
        String paymentFilter = buildDerivedPaymentStatusFilter(criteria.derivedPaymentStatuses());
        String medRecFilter  = buildMedicalRecordsStatusFilter(criteria.medicalRecordsStatuses());
        if (statusFilter  != null) additionalWhere.append(statusFilter);
        if (paymentFilter != null) additionalWhere.append(paymentFilter);
        if (medRecFilter  != null) additionalWhere.append(medRecFilter);

        placeholders.put("additionalWhere", additionalWhere.toString());
        return placeholders;
    }

    private Map<String, Object> buildQueryParams(boolean isActorPatient, boolean isActorDoctor, Long facilityId, ApptListQueryCriteria criteria) {
        Map<String, Object> params = new HashMap<>();
        addCommonFilterParams(params, facilityId, criteria);

        if (criteria.query() != null && !criteria.query().trim().isEmpty()) {
            addSearchParams(params, isActorPatient, isActorDoctor, criteria.query());
        }

        boolean needsStatusParams = hasDerivedStatusFilters(criteria.derivedStatuses()) ||
                hasDerivedPaymentStatusFilters(criteria.derivedPaymentStatuses());
        if (needsStatusParams) {
            params.put("now", LocalDateTime.now());
            params.put("tentative",    ApptStatus.TENTATIVE);
            params.put("confirmed",    ApptStatus.CONFIRMED);
            params.put("completed",    ApptStatus.COMPLETED);
            params.put("cancelled",    ApptStatus.CANCELLED);
            params.put("payPending",   ApptPaymentStatus.PENDING);
            params.put("paySuccess",   ApptPaymentStatus.SUCCESS);
            params.put("payCancelled", ApptPaymentStatus.CANCELLED);
        }

        return params;
    }

    private String buildDerivedStatusFilter(List<ApptDerivedStatus> filters) {
        if (filters == null || filters.isEmpty()) return null;

        StringBuilder sb = new StringBuilder(" AND (");
        boolean first = true;
        for (ApptDerivedStatus filter : filters) {
            if (!first) sb.append(" OR ");
            first = false;
            switch (filter) {
                case PAYMENT_PENDING      -> sb.append("(a.status = :tentative AND a.holdExpiresAt > :now)");
                case RESERVATION_EXPIRED  -> sb.append("(a.status = :tentative AND a.holdExpiresAt < :now)");
                case CONFIRMED            -> sb.append("(a.status = :confirmed AND (a.isExpired = false OR a.isExpired IS NULL))");
                case COMPLETED            -> sb.append("a.status = :completed");
                case CANCELLED            -> sb.append("a.status = :cancelled");
                case EXPIRED              -> sb.append("(a.status = :confirmed AND a.isExpired = true)");
            }
        }
        return sb.append(")").toString();
    }

    private String buildDerivedPaymentStatusFilter(List<ApptDerivedPaymentStatus> filters) {
        if (filters == null || filters.isEmpty()) return null;

        StringBuilder sb = new StringBuilder(" AND (");
        boolean first = true;
        for (ApptDerivedPaymentStatus filter : filters) {
            if (!first) sb.append(" OR ");
            first = false;
            switch (filter) {
                case NO_CHARGE           -> sb.append("a.isFreeAppointment = true");
                case PENDING             -> sb.append("(pay.status = :payPending AND a.holdExpiresAt > :now)");
                case RESERVATION_EXPIRED -> sb.append("(pay.status = :payPending AND a.holdExpiresAt < :now)");
                case PAID                -> sb.append("(pay.status = :paySuccess AND (pay.refundedAmount IS NULL OR pay.refundedAmount = 0))");
                case CANCELLED           -> sb.append("pay.status = :payCancelled");
                case REFUNDED            -> sb.append("(pay.status = :paySuccess AND pay.refundedAmount IS NOT NULL AND pay.refundedAmount > 0)");
            }
        }
        return sb.append(")").toString();
    }

    private String buildMedicalRecordsStatusFilter(List<MedicalRecordsStatus> filters) {
        if (filters == null || filters.isEmpty()) return null;

        StringBuilder sb = new StringBuilder(" AND (");
        boolean first = true;
        for (MedicalRecordsStatus filter : filters) {
            if (!first) sb.append(" OR ");
            first = false;
            switch (filter) {
                case NO       -> sb.append("(a.hasMedicalRecordsToUpload = false AND NOT EXISTS (SELECT 1 FROM PatientUploadedReport pur WHERE pur.appointmentId = a.apptId AND pur.isActive = true))");
                case UPLOADED -> sb.append("(EXISTS (SELECT 1 FROM PatientUploadedReport pur WHERE pur.appointmentId = a.apptId AND pur.isActive = true))");
                case PENDING  -> sb.append("(a.hasMedicalRecordsToUpload = true AND NOT EXISTS (SELECT 1 FROM PatientUploadedReport pur WHERE pur.appointmentId = a.apptId AND pur.isActive = true))");
            }
        }
        return sb.append(")").toString();
    }

    private String buildOrderByClause(List<SortCriteria> sortCriteriaList) {
        if (sortCriteriaList == null || sortCriteriaList.isEmpty()) return null;

        StringBuilder orderBy = new StringBuilder();
        boolean first = true;
        for (SortCriteria sc : sortCriteriaList) {
            if (sc.getField() == null || sc.getField().trim().isEmpty()) continue;
            String col = SORT_COLUMNS.get(sc.getField());
            if (col == null) continue; // skip unknown fields (security)
            if (!first) orderBy.append(", ");
            first = false;
            orderBy.append(col).append(" ")
                    .append(sc.getDirection() != null ? sc.getDirection().name() : SortDirection.ASC.name());
        }
        return !orderBy.isEmpty() ? orderBy.toString() : null;
    }

    private List<ApptListItemProj> executeDataQuery(String jpql, Map<String, Object> params, ApptListQueryCriteria criteria) {
        TypedQuery<ApptListItemProj> query = em.createQuery(jpql, ApptListItemProj.class);
        setQueryParams(query, params);
        query.setFirstResult(criteria.pageNumber() * criteria.pageSize());
        query.setMaxResults(criteria.pageSize());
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
            SELECT COUNT(DISTINCT a.apptId)
            FROM ApptEntity a
            LEFT JOIN PatientEntity p ON a.patientId = p.patientId
            LEFT JOIN DoctorEntity d ON a.doctorId = d.staffId
            LEFT JOIN StaffEntity s ON d.staffId = s.staffId
            LEFT JOIN DoctorSlotEntity ds ON a.slotId = ds.slotId
            LEFT JOIN ApptPaymentEntity pay ON a.apptPaymentId = pay.apptPaymentId
            LEFT JOIN ClinicalCategoryEntity cc ON a.clinicalCategoryId = cc.clinicalCategoryId
            LEFT JOIN AppointmentTypeMasterEntity at ON a.apptTypeId = at.id
            LEFT JOIN ApptCancellationEntity canc ON canc.apptId = a.apptId
            WHERE a.facilityId = :facilityId
            ${additionalWhere}
            ${statusCondition}
            """;

    @Override
    public ApptDerivedStatusCount getStatusCounts(boolean isActorPatient, boolean isActorDoctor, Long facilityId, ApptListQueryCriteria criteria) {
        Map<String, String> basePlaceholders = buildBaseCountPlaceholders(isActorPatient, isActorDoctor, criteria);
        Map<String, Object> baseParams       = buildBaseCountParams(isActorPatient, isActorDoctor, facilityId, criteria);

        LocalDateTime now = LocalDateTime.now();

        Long paymentPendingCount     = executeStatusCountQuery(basePlaceholders, baseParams,
                "AND a.status = :statusParam AND a.holdExpiresAt > :now",
                Map.of("statusParam", ApptStatus.TENTATIVE, "now", now));
        Long reservationExpiredCount = executeStatusCountQuery(basePlaceholders, baseParams,
                "AND a.status = :statusParam AND a.holdExpiresAt < :now",
                Map.of("statusParam", ApptStatus.TENTATIVE, "now", now));
        Long confirmedCount          = executeStatusCountQuery(basePlaceholders, baseParams,
                "AND a.status = :statusParam AND (a.isExpired = false OR a.isExpired IS NULL)",
                Map.of("statusParam", ApptStatus.CONFIRMED));
        Long completedCount          = executeStatusCountQuery(basePlaceholders, baseParams,
                "AND a.status = :statusParam",
                Map.of("statusParam", ApptStatus.COMPLETED));
        Long cancelledCount          = executeStatusCountQuery(basePlaceholders, baseParams,
                "AND a.status = :statusParam",
                Map.of("statusParam", ApptStatus.CANCELLED));
        Long expiredCount            = executeStatusCountQuery(basePlaceholders, baseParams,
                "AND a.status = :statusParam AND a.isExpired = true",
                Map.of("statusParam", ApptStatus.CONFIRMED));

        return new ApptDerivedStatusCount(
                paymentPendingCount, reservationExpiredCount,
                confirmedCount, cancelledCount, completedCount, expiredCount
        );
    }

    private Map<String, String> buildBaseCountPlaceholders(boolean isActorPatient, boolean isActorDoctor, ApptListQueryCriteria criteria) {
        StringBuilder additionalWhere = new StringBuilder();
        appendCommonFilters(additionalWhere, criteria);

        if (criteria.query() != null && !criteria.query().trim().isEmpty()) {
            additionalWhere.append(buildSearchFragment(isActorPatient, isActorDoctor, criteria.query()));
        }

        String paymentFilter = buildDerivedPaymentStatusFilter(criteria.derivedPaymentStatuses());
        String medRecFilter = buildMedicalRecordsStatusFilter(criteria.medicalRecordsStatuses());
        if (paymentFilter != null) additionalWhere.append(paymentFilter);
        if (medRecFilter != null) additionalWhere.append(medRecFilter);

        return new HashMap<>(Map.of("additionalWhere", additionalWhere.toString()));
    }

    private Map<String, Object> buildBaseCountParams(boolean isActorPatient, boolean isActorDoctor, Long facilityId, ApptListQueryCriteria criteria) {
        Map<String, Object> params = new HashMap<>();
        addCommonFilterParams(params, facilityId, criteria);

        if (criteria.query() != null && !criteria.query().trim().isEmpty()) {
            addSearchParams(params, isActorPatient, isActorDoctor, criteria.query());
        }

        if (hasDerivedPaymentStatusFilters(criteria.derivedPaymentStatuses())) {
            params.put("now", LocalDateTime.now());
            params.put("payPending", ApptPaymentStatus.PENDING);
            params.put("paySuccess", ApptPaymentStatus.SUCCESS);
            params.put("payCancelled", ApptPaymentStatus.CANCELLED);
        }

        return params;
    }

    private Long executeStatusCountQuery(Map<String, String> basePlaceholders, Map<String, Object> baseParams,
                                         String statusCondition, Map<String, Object> statusParams) {
        Map<String, String> placeholders = new HashMap<>(basePlaceholders);
        placeholders.put("statusCondition", statusCondition);

        Map<String, Object> allParams = new HashMap<>(baseParams);
        allParams.putAll(statusParams);

        String jpql = StringSubstitutor.replace(STATUS_COUNT_BASE_TEMPLATE, placeholders);
        return executeCountQuery(jpql, allParams);
    }

    //#endregion

    private boolean hasDerivedStatusFilters(List<ApptDerivedStatus> filters) {
        return filters != null && !filters.isEmpty();
    }

    private boolean hasDerivedPaymentStatusFilters(List<ApptDerivedPaymentStatus> filters) {
        return filters != null && !filters.isEmpty();
    }
}
