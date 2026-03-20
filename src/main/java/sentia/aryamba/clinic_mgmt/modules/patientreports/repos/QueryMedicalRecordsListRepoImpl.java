package sentia.aryamba.clinic_mgmt.modules.patientreports.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.QueryMedicalRecordsListReq;
import sentia.aryamba.clinic_mgmt.modules.patientreports.projs.MedicalRecordListItemProj;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
@Slf4j
public class QueryMedicalRecordsListRepoImpl implements QueryMedicalRecordsListRepo {

    @PersistenceContext
    private EntityManager em;

    private static final String DATA_QUERY_TEMPLATE = """
            SELECT new sentia.aryamba.clinic_mgmt.modules.patientreports.projs.MedicalRecordListItemProj(
                r.patientUploadedReportId,
                r.appointmentId,
                r.reportDoneAt,
                r.reportDoneLocation,
                r.reportDoneFacilityName,
                r.reportType,
                r.reportOriginalName,
                r.createdAt,
                r.reportUrl
            )
            FROM PatientUploadedReport r
            WHERE r.isActive = true
            ${additionalWhere}
            ORDER BY r.createdAt DESC, r.patientUploadedReportId DESC
            """;

    private static final String COUNT_QUERY_TEMPLATE = """
            SELECT COUNT(r.patientUploadedReportId)
            FROM PatientUploadedReport r
            WHERE r.isActive = true
            ${additionalWhere}
            """;

    private static final String PATIENT_ID_FRAGMENT = " AND r.patientId = :patientId";
    private static final String APPT_ID_FRAGMENT = " AND r.appointmentId = :apptId";

    @Override
    public PagedDbRes<MedicalRecordListItemProj> queryMedicalRecordsList(
            Long facilityId,
            QueryMedicalRecordsListReq req
    ) {
        Map<String, String> placeholders = buildPlaceholders(req);
        Map<String, Object> queryParams = buildQueryParams(req);

        String dataQuery = StringSubstitutor.replace(DATA_QUERY_TEMPLATE, placeholders);
        String countQuery = StringSubstitutor.replace(COUNT_QUERY_TEMPLATE, placeholders);

        List<MedicalRecordListItemProj> results = executeDataQuery(dataQuery, queryParams, req);
        Long total = executeCountQuery(countQuery, queryParams);

        return new PagedDbRes<>(results, total);
    }

    private Map<String, String> buildPlaceholders(QueryMedicalRecordsListReq req) {
        Map<String, String> placeholders = new HashMap<>();
        StringBuilder additionalWhere = new StringBuilder();

        if (req.getPatientId() != null) {
            additionalWhere.append(PATIENT_ID_FRAGMENT);
        }
        if (req.getApptId() != null) {
            additionalWhere.append(APPT_ID_FRAGMENT);
        }

        placeholders.put("additionalWhere", additionalWhere.toString());
        return placeholders;
    }

    private Map<String, Object> buildQueryParams(QueryMedicalRecordsListReq req) {
        Map<String, Object> params = new HashMap<>();

        if (req.getPatientId() != null) {
            params.put("patientId", req.getPatientId());
        }
        if (req.getApptId() != null) {
            params.put("apptId", req.getApptId());
        }

        return params;
    }

    private List<MedicalRecordListItemProj> executeDataQuery(
            String jpql,
            Map<String, Object> params,
            QueryMedicalRecordsListReq req
    ) {
        TypedQuery<MedicalRecordListItemProj> query = em.createQuery(jpql, MedicalRecordListItemProj.class);
        setQueryParams(query, params);
        query.setFirstResult(req.getPageNumber() * req.getPageSize());
        query.setMaxResults(req.getPageSize());
        log.debug("[DATA QUERY] {}", buildInterpolatedQuery(jpql, params));
        return query.getResultList();
    }

    private Long executeCountQuery(String jpql, Map<String, Object> params) {
        TypedQuery<Long> query = em.createQuery(jpql, Long.class);
        setQueryParams(query, params);
        log.debug("[COUNT QUERY] {}", buildInterpolatedQuery(jpql, params));
        return query.getSingleResult();
    }

    private void setQueryParams(TypedQuery<?> query, Map<String, Object> params) {
        for (jakarta.persistence.Parameter<?> param : query.getParameters()) {
            if (param.getName() != null && params.containsKey(param.getName())) {
                query.setParameter(param.getName(), params.get(param.getName()));
            }
        }
    }

    /**
     * Builds a human-readable version of the JPQL query with named parameters
     * replaced by their actual values — intended for debug logging only.
     */
    private String buildInterpolatedQuery(String jpql, Map<String, Object> params) {
        String interpolated = jpql;
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            Object value = entry.getValue();
            String replacement = (value instanceof String)
                    ? "'" + value + "'"
                    : String.valueOf(value);
            interpolated = interpolated.replace(":" + entry.getKey(), replacement);
        }
        return interpolated;
    }
}