package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.core.utils.ParseUtils;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptListItem;
import sentia.aryamba.clinic_mgmt.modules.appointments.specs.QueryApptsSpecs;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortBuilder;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortDirection;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository implementation for querying appointments with filtering, sorting, and pagination.
 */
@Repository
@Slf4j
public class QueryApptsRepoImpl implements QueryApptsRepo {

    @PersistenceContext
    private EntityManager em;

    private static final String DATA_QUERY_TEMPLATE = """
            SELECT new sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptListItem(
                a.apptId, a.status,
                a.patientId, p.name,
                a.doctorId, s.firstName, s.lastName,
                ds.startsAt, ds.endsAt,
                pay.status, a.isFreeAppointment, a.hasRecordsToUpload,
                a.createdAt
            )
            FROM ApptEntity a
            LEFT JOIN DoctorEntity d ON a.doctorId = d.staffId
            LEFT JOIN StaffEntity s ON d.staffId = s.staffId
            LEFT JOIN PatientEntity p ON a.patientId = p.patientId
            LEFT JOIN DoctorSlotEntity ds ON a.slotId = ds.slotId
            LEFT JOIN ApptPaymentEntity pay ON a.apptPaymentId = pay.apptPaymentId
            WHERE 1=1
            ${additionalWhere}
            ORDER BY ${orderBy}
            """;

    private static final String COUNT_QUERY_TEMPLATE = """
            SELECT COUNT(a.apptId)
            FROM ApptEntity a
            LEFT JOIN DoctorEntity d ON a.doctorId = d.staffId
            LEFT JOIN StaffEntity s ON d.staffId = s.staffId
            LEFT JOIN PatientEntity p ON a.patientId = p.patientId
            LEFT JOIN DoctorSlotEntity ds ON a.slotId = ds.slotId
            LEFT JOIN ApptPaymentEntity pay ON a.apptPaymentId = pay.apptPaymentId
            WHERE 1=1
            ${additionalWhere}
            """;

    private static final Map<String, String> APPT_SORT_FIELDS = Map.ofEntries(
            Map.entry("apptId", "a.apptId"),
            Map.entry("status", "a.status"),
            Map.entry("patientName", "p.name"),
            Map.entry("doctorFirstName", "s.firstName"),
            Map.entry("doctorLastName", "s.lastName"),
            Map.entry("slotStartsAt", "ds.startsAt"),
            Map.entry("slotEndsAt", "ds.endsAt"),
            Map.entry("paymentStatus", "pay.status"),
            Map.entry("createdAt", "a.createdAt")
    );

    private static final List<SortCriteria> DEFAULT_SORT = List.of(
            new SortCriteria("createdAt", SortDirection.DESC),
            new SortCriteria("apptId", SortDirection.DESC)
    );

    private static final String DEFAULT_ORDER_BY = "a.createdAt DESC, a.apptId DESC";

    private static final String FACILITY_FRAGMENT = " AND s.facilityId = :facilityId";
    private static final String DOCTOR_FRAGMENT = " AND a.doctorId = :doctorId";
    private static final String PATIENT_FRAGMENT = " AND a.patientId = :patientId";
    private static final String STATUSES_FRAGMENT = " AND a.status IN :statuses";
    private static final String PAYMENT_STATUSES_FRAGMENT = " AND pay.status IN :paymentStatuses";
    private static final String SLOT_STARTS_AT_FRAGMENT = " AND ds.startsAt >= :startsAt";
    private static final String SLOT_ENDS_AT_FRAGMENT = " AND ds.endsAt < :endsAt";

    private static final String CREATED_AT_FROM_FRAGMENT = " AND a.createdAt >= :createdAtFrom";
    private static final String CREATED_AT_TO_FRAGMENT = " AND a.createdAt < :createdAtTo";
    private static final String IS_FREE_APPOINTMENT_FRAGMENT = " AND a.isFreeAppointment = :isFreeAppointment";

    private static final String SEARCH_FRAGMENT = """
             AND (
                OR LOWER(p.name) LIKE LOWER(CONCAT('%', :searchQuery, '%'))
                OR LOWER(s.firstName) LIKE LOWER(CONCAT('%', :searchQuery, '%'))
                OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', :searchQuery, '%'))
                OR LOWER(s.phone) LIKE LOWER(CONCAT('%', :searchQuery, '%'))
                ${apptIdSearch}
            )
            """;

    private static final String APPT_ID_SEARCH_FRAGMENT = " OR a.apptId = :apptIdSearch";

    @Override
    public PagedDbRes<ApptListItem> queryAppts(QueryApptsSpecs specs) {
        String orderBy = buildOrderBy(specs);
        Map<String, String> placeholders = buildPlaceholders(specs, orderBy);
        Map<String, Object> queryParams = buildQueryParams(specs);

        String dataQuery = StringSubstitutor.replace(DATA_QUERY_TEMPLATE, placeholders);
        String countQuery = StringSubstitutor.replace(COUNT_QUERY_TEMPLATE, placeholders);

        List<ApptListItem> results = executeDataQuery(dataQuery, queryParams, specs);
        Long total = executeCountQuery(countQuery, queryParams);

        return new PagedDbRes<>(results, total);
    }

    private String buildOrderBy(QueryApptsSpecs specs) {
        SortBuilder sortBuilder = new SortBuilder(APPT_SORT_FIELDS, DEFAULT_SORT);
        String orderBy = sortBuilder.buildOrderBy(specs.getSort());
        return orderBy != null ? orderBy : DEFAULT_ORDER_BY;
    }

    private Map<String, String> buildPlaceholders(QueryApptsSpecs specs, String orderBy) {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("orderBy", orderBy);

        StringBuilder additionalWhere = new StringBuilder();

        if (specs.getFacilityId() != null) {
            additionalWhere.append(FACILITY_FRAGMENT);
        }

        if (specs.getDoctorId() != null) {
            additionalWhere.append(DOCTOR_FRAGMENT);
        }

        if (specs.getPatientId() != null) {
            additionalWhere.append(PATIENT_FRAGMENT);
        }

        if (specs.getStatuses() != null && !specs.getStatuses().isEmpty()) {
            additionalWhere.append(STATUSES_FRAGMENT);
        }

        if (specs.getPaymentStatuses() != null && !specs.getPaymentStatuses().isEmpty()) {
            additionalWhere.append(PAYMENT_STATUSES_FRAGMENT);
        }

        if (specs.getSlotStartsAt() != null) {
            additionalWhere.append(SLOT_STARTS_AT_FRAGMENT);
        }

        if (specs.getSlotEndsAt() != null) {
            additionalWhere.append(SLOT_ENDS_AT_FRAGMENT);
        }

        if (specs.getCreatedAtFrom() != null) {
            additionalWhere.append(CREATED_AT_FROM_FRAGMENT);
        }

        if (specs.getCreatedAtTo() != null) {
            additionalWhere.append(CREATED_AT_TO_FRAGMENT);
        }

        if (specs.getIsFreeAppointment() != null) {
            additionalWhere.append(IS_FREE_APPOINTMENT_FRAGMENT);
        }

        if (specs.getSearchQuery() != null && !specs.getSearchQuery().isBlank()) {
            Long idQuery = ParseUtils.toLongOrNull(specs.getSearchQuery());
            Map<String, String> searchPlaceholders = new HashMap<>();
            searchPlaceholders.put("apptIdSearch", idQuery != null ? APPT_ID_SEARCH_FRAGMENT : "");
            additionalWhere.append(StringSubstitutor.replace(SEARCH_FRAGMENT, searchPlaceholders));
        }

        placeholders.put("additionalWhere", additionalWhere.toString());
        return placeholders;
    }

    private Map<String, Object> buildQueryParams(QueryApptsSpecs specs) {
        Map<String, Object> params = new HashMap<>();

        if (specs.getFacilityId() != null) {
            params.put("facilityId", specs.getFacilityId());
        }

        if (specs.getDoctorId() != null) {
            params.put("doctorId", specs.getDoctorId());
        }

        if (specs.getPatientId() != null) {
            params.put("patientId", specs.getPatientId());
        }

        if (specs.getStatuses() != null && !specs.getStatuses().isEmpty()) {
            params.put("statuses", specs.getStatuses());
        }

        if (specs.getPaymentStatuses() != null && !specs.getPaymentStatuses().isEmpty()) {
            params.put("paymentStatuses", specs.getPaymentStatuses());
        }

        if (specs.getSlotStartsAt() != null) {
            params.put("startsAt", specs.getSlotStartsAt());
        }

        if (specs.getSlotEndsAt() != null) {
            params.put("endsAt", specs.getSlotEndsAt());
        }

        if (specs.getCreatedAtFrom() != null) {
            params.put("createdAtFrom", specs.getCreatedAtFrom());
        }

        if (specs.getCreatedAtTo() != null) {
            params.put("createdAtTo", specs.getCreatedAtTo());
        }

        if (specs.getIsFreeAppointment() != null) {
            params.put("isFreeAppointment", specs.getIsFreeAppointment());
        }

        if (specs.getSearchQuery() != null && !specs.getSearchQuery().isBlank()) {
            params.put("searchQuery", specs.getSearchQuery());
            Long idQuery = ParseUtils.toLongOrNull(specs.getSearchQuery());
            if (idQuery != null) {
                params.put("apptIdSearch", idQuery);
            }
        }

        return params;
    }

    private List<ApptListItem> executeDataQuery(String jpql, Map<String, Object> params, QueryApptsSpecs specs) {
        TypedQuery<ApptListItem> query = em.createQuery(jpql, ApptListItem.class);
        params.forEach(query::setParameter);
        query.setFirstResult(specs.getPageNumber() * specs.getPageSize());
        query.setMaxResults(specs.getPageSize());
        return query.getResultList();
    }

    private Long executeCountQuery(String jpql, Map<String, Object> params) {
        TypedQuery<Long> query = em.createQuery(jpql, Long.class);
        params.forEach(query::setParameter);
        return query.getSingleResult();
    }
}