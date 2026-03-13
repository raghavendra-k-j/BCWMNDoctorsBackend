package sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants.PatientConst;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.constants.DoctorSlotConst;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.SlotStatus;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.projs.DoctorSlotsProj;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.specs.QueryDoctorSlotsSpecs;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.DoctorConst;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.StaffConst;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Repository
@RequiredArgsConstructor
@Slf4j
public class QueryDoctorSlotRepoImpl implements QueryDoctorSlotRepo {

    private static final Pattern SALUTATION_PATTERN = Pattern.compile("^([A-Za-z]+)\\.?\\s+(.+)$");
    private static final String DATA_QUERY_TEMPLATE = """
            SELECT
              s.${staffId} AS doctorId,
              s.${salutation} AS salutation,
              s.${firstName} AS firstName,
              s.${lastName} AS lastName,
              s.${profilePictureUrl} AS profilePictureUrl,
              s.${showProfilePicture} AS showProfilePicture,
              d.${speciality} AS specialization,
              d.${yearsOfExperience} AS yearsOfExperience,
              JSON_ARRAYAGG(
                JSON_OBJECT(
                  'slotId', ds.${slotId},
                  'startsAt', DATE_FORMAT(ds.${startsAt}, '%Y-%m-%dT%H:%i:%s'),
                  'endsAt', DATE_FORMAT(ds.${endsAt}, '%Y-%m-%dT%H:%i:%s'),
                  'status', ds.${status}
                )
              ) AS slotsJson
            FROM ${doctorSlotTbl} ds
            INNER JOIN ${doctorTbl} d ON ds.${doctorId} = d.${doctorId}
            INNER JOIN ${staffTbl} s ON d.${doctorId} = s.${staffId}
            WHERE ds.${status} = :status
              AND ds.${startsAt} >= :startsAt
              AND ds.${endsAt} < :endsAt
              AND s.${isActive} = :isActive
              AND s.${accountSetupCompleted} = true
              ${additionalWhere}
            GROUP BY s.${staffId}, s.${salutation}, s.${firstName}, s.${lastName},
                     s.${profilePictureUrl}, s.${showProfilePicture},
                     d.${speciality}, d.${yearsOfExperience}
            ORDER BY s.${staffId}
            """;
    private static final String COUNT_QUERY_TEMPLATE = """
            SELECT COUNT(DISTINCT ds.${doctorId})
            FROM ${doctorSlotTbl} ds
            INNER JOIN ${doctorTbl} d ON ds.${doctorId} = d.${doctorId}
            INNER JOIN ${staffTbl} s ON d.${doctorId} = s.${staffId}
            WHERE ds.${status} = :status
              AND ds.${startsAt} >= :startsAt
              AND ds.${endsAt} < :endsAt
              AND s.${isActive} = :isActive
              AND s.${accountSetupCompleted} = true
              ${additionalWhere}
            """;
    private static final Map<String, String> BASE_PLACEHOLDERS = Map.ofEntries(
            Map.entry("staffId", StaffConst.COL_STAFF_ID),
            Map.entry("salutation", StaffConst.COL_SALUTATION),
            Map.entry("firstName", StaffConst.COL_FIRST_NAME),
            Map.entry("lastName", StaffConst.COL_LAST_NAME),
            Map.entry("profilePictureUrl", StaffConst.COL_PROFILE_PICTURE_URL),
            Map.entry("showProfilePicture", StaffConst.COL_SHOW_PROFILE_PICTURE),
            Map.entry("facilityId", StaffConst.COL_FACILITY_ID),
            Map.entry("email", StaffConst.COL_EMAIL),
            Map.entry("phone", StaffConst.COL_PHONE),
            Map.entry("accountSetupCompleted", PatientConst.COL_ACCOUNT_SETUP_COMPLETED),
            Map.entry("doctorTbl", DoctorConst.TBL_DOCTOR),
            Map.entry("staffTbl", StaffConst.TBL_STAFF),
            Map.entry("doctorId", DoctorConst.COL_DOCTOR_ID),
            Map.entry("speciality", DoctorConst.COL_SPECIALITY),
            Map.entry("yearsOfExperience", DoctorConst.COL_YEARS_OF_EXPERIENCE),
            Map.entry("doctorSlotTbl", DoctorSlotConst.TABLE_NAME),
            Map.entry("slotId", DoctorSlotConst.COL_SLOT_ID),
            Map.entry("startsAt", DoctorSlotConst.COL_STARTS_AT),
            Map.entry("endsAt", DoctorSlotConst.COL_ENDS_AT),
            Map.entry("status", DoctorSlotConst.COL_STATUS),
            Map.entry("isActive", EntityConst.COL_IS_ACTIVE)
    );
    private static final String SEARCH_FRAGMENT = """
             AND (
               s.${staffId} = :staffId OR
               LOWER(s.${firstName}) LIKE :searchLike OR
               LOWER(s.${lastName}) LIKE :searchLike OR
               LOWER(CONCAT(s.${firstName}, ' ', s.${lastName})) LIKE :searchLike OR
               LOWER(s.${email}) LIKE :searchLike OR
               s.${phone} LIKE :searchLike
               ${salutationFragment}
            )
            """;
    // Appended inside the search OR block when a salutation is detected
    private static final String SALUTATION_FRAGMENT = """
             OR (
               LOWER(s.${salutation}) = :detectedSalutation AND (
                 LOWER(s.${firstName}) LIKE :nameAfterSalutationLike OR
                 LOWER(s.${lastName}) LIKE :nameAfterSalutationLike OR
                 LOWER(CONCAT(s.${firstName}, ' ', s.${lastName})) LIKE :nameAfterSalutationLike
               )
             )
            """;
    private static final String FACILITY_FRAGMENT = " AND s.${facilityId} = :facilityId";
    private final EntityManager em;

    @Override
    public PagedDbRes<DoctorSlotsProj> queryDoctorSlots(QueryDoctorSlotsSpecs specs) {
        specs.normalizePageParams();

        String rawSearch = specs.getSearchQuery();
        boolean needsSearch = rawSearch != null && !rawSearch.isBlank();
        boolean hasFacilityId = specs.getFacilityId() != null;

        // Resolve salutation match before building placeholders
        Matcher salutationMatcher = needsSearch
                ? SALUTATION_PATTERN.matcher(rawSearch.trim())
                : null;
        boolean hasSalutation = salutationMatcher != null && salutationMatcher.matches();

        Map<String, String> placeholders = buildPlaceholders(needsSearch, hasFacilityId, hasSalutation);
        Map<String, Object> queryParams = buildQueryParams(specs, needsSearch, hasFacilityId, hasSalutation, salutationMatcher);

        String dataQuery = StringSubstitutor.replace(DATA_QUERY_TEMPLATE, placeholders);
        String countQuery = StringSubstitutor.replace(COUNT_QUERY_TEMPLATE, placeholders);

        List<DoctorSlotsProj> results = executeDataQuery(dataQuery, queryParams, specs);
        Long total = executeCountQuery(countQuery, queryParams);

        return new PagedDbRes<>(results, total);
    }

    private Map<String, String> buildPlaceholders(boolean needsSearch, boolean hasFacilityId, boolean hasSalutation) {
        Map<String, String> placeholders = new HashMap<>(BASE_PLACEHOLDERS);
        StringBuilder additionalWhere = new StringBuilder();

        if (hasFacilityId) {
            additionalWhere.append(StringSubstitutor.replace(FACILITY_FRAGMENT, BASE_PLACEHOLDERS));
        }
        if (needsSearch) {
            // Resolve the inner salutation fragment first, then inject into SEARCH_FRAGMENT
            Map<String, String> searchPh = new HashMap<>(BASE_PLACEHOLDERS);
            searchPh.put("salutationFragment",
                    hasSalutation ? StringSubstitutor.replace(SALUTATION_FRAGMENT, BASE_PLACEHOLDERS) : "");
            additionalWhere.append(StringSubstitutor.replace(SEARCH_FRAGMENT, searchPh));
        }

        placeholders.put("additionalWhere", additionalWhere.toString());
        return placeholders;
    }

    private Map<String, Object> buildQueryParams(QueryDoctorSlotsSpecs specs,
                                                 boolean needsSearch,
                                                 boolean hasFacilityId,
                                                 boolean hasSalutation,
                                                 Matcher salutationMatcher) {
        Map<String, Object> params = new HashMap<>();
        params.put("status", SlotStatus.AVAILABLE.getValue());
        params.put("startsAt", specs.getStartsAt());
        params.put("endsAt", specs.getEndsAt());
        params.put("isActive", true);

        if (hasFacilityId) {
            params.put("facilityId", specs.getFacilityId());
        }

        if (needsSearch) {
            String searchQuery = specs.getSearchQuery().trim();

            // ID search — strip leading '#' if present
            String staffIdQuery = searchQuery.startsWith("#")
                    ? searchQuery.substring(1)
                    : searchQuery;
            params.put("staffId", staffIdQuery);
            params.put("searchLike", "%" + searchQuery.toLowerCase() + "%");

            // Salutation-aware params
            if (hasSalutation) {
                params.put("detectedSalutation", salutationMatcher.group(1).trim().toLowerCase());
                params.put("nameAfterSalutationLike", "%" + salutationMatcher.group(2).trim().toLowerCase() + "%");
            }
        }

        return params;
    }

    private List<DoctorSlotsProj> executeDataQuery(String sql, Map<String, Object> params,
                                                   QueryDoctorSlotsSpecs specs) {
        Query query = em.createNativeQuery(sql);
        params.forEach(query::setParameter);
        query.setFirstResult(specs.getPageNumber() * specs.getPageSize());
        query.setMaxResults(specs.getPageSize());

        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();

        return rows.stream().map(row -> new DoctorSlotsProj(
                ((Number) row[0]).longValue(),
                (String) row[1],
                (String) row[2],
                (String) row[3],
                (String) row[4],
                (Boolean) row[5],
                (String) row[6],
                (Integer) row[7],
                (String) row[8])
        ).toList();
    }

    private Long executeCountQuery(String sql, Map<String, Object> params) {
        Query query = em.createNativeQuery(sql);
        params.forEach(query::setParameter);
        return ((Number) query.getSingleResult()).longValue();
    }
}