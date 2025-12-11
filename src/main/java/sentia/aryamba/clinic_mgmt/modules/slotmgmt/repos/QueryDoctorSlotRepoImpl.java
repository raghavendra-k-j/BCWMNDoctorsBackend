package sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.SlotStatus;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.projs.DoctorSlotsProj;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.specs.QueryDoctorSlotsSpecs;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.DoctorConst;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.StaffConst;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
@Slf4j
public class QueryDoctorSlotRepoImpl implements QueryDoctorSlotRepo {

    private final EntityManager em;

    private static final String DATA_QUERY_TEMPLATE = """
            SELECT
              s.${staffId} AS doctorId,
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
              ${additionalWhere}
            GROUP BY s.${staffId}, s.${firstName}, s.${lastName},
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
              ${additionalWhere}
            """;

    private static final Map<String, String> BASE_PLACEHOLDERS = Map.ofEntries(
            Map.entry("staffId", StaffConst.COL_STAFF_ID),
            Map.entry("firstName", StaffConst.COL_FIRST_NAME),
            Map.entry("lastName", StaffConst.COL_LAST_NAME),
            Map.entry("profilePictureUrl", StaffConst.COL_PROFILE_PICTURE_URL),
            Map.entry("showProfilePicture", StaffConst.COL_SHOW_PROFILE_PICTURE),
            Map.entry("facilityId", StaffConst.COL_FACILITY_ID),
            Map.entry("branchId", StaffConst.COL_BRANCH_ID),
            Map.entry("email", StaffConst.COL_EMAIL),
            Map.entry("phone", StaffConst.COL_PHONE),
            Map.entry("doctorTbl", DoctorConst.TBL_DOCTOR),
            Map.entry("staffTbl", StaffConst.TBL_STAFF),
            Map.entry("doctorId", DoctorConst.COL_DOCTOR_ID),
            Map.entry("speciality", DoctorConst.COL_SPECIALITY),
            Map.entry("yearsOfExperience", DoctorConst.COL_YEARS_OF_EXPERIENCE),
            Map.entry("doctorSlotTbl", DBConstants.TblDoctorTimeslots.TABLE_NAME),
            Map.entry("slotId", DBConstants.TblDoctorTimeslots.SLOT_ID),
            Map.entry("startsAt", DBConstants.TblDoctorTimeslots.SLOT_START),
            Map.entry("endsAt", DBConstants.TblDoctorTimeslots.SLOT_END),
            Map.entry("status", DBConstants.TblDoctorTimeslots.STATUS)
    );

    private static final String SEARCH_FRAGMENT = """
             AND (
               LOWER(s.${firstName}) LIKE :searchLike OR
               LOWER(s.${lastName}) LIKE :searchLike OR
               LOWER(s.${email}) LIKE :searchLike OR
               s.${phone} LIKE :searchLike
            )
            """;

    private static final String FACILITY_FRAGMENT = " AND ds.${facilityId} = :facilityId";
    private static final String BRANCH_FRAGMENT = " AND ds.${branchId} = :branchId";

    @Override
    public PagedDbRes<DoctorSlotsProj> queryDoctorSlots(QueryDoctorSlotsSpecs specs) {
        specs.normalizePageParams();

        boolean needsSearch = specs.getSearchQuery() != null && !specs.getSearchQuery().isBlank();
        boolean hasFacilityId = specs.getFacilityId() != null;
        boolean hasBranchId = specs.getBranchId() != null && hasFacilityId;

        Map<String, String> placeholders = buildPlaceholders(needsSearch, hasFacilityId, hasBranchId);
        Map<String, Object> queryParams = buildQueryParams(specs, needsSearch, hasFacilityId, hasBranchId);

        String dataQuery = StringSubstitutor.replace(DATA_QUERY_TEMPLATE, placeholders);
        String countQuery = StringSubstitutor.replace(COUNT_QUERY_TEMPLATE, placeholders);

        List<DoctorSlotsProj> results = executeDataQuery(dataQuery, queryParams, specs);
        Long total = executeCountQuery(countQuery, queryParams);

        return new PagedDbRes<>(results, total);
    }

    private Map<String, String> buildPlaceholders(boolean needsSearch, boolean hasFacilityId, boolean hasBranchId) {
        Map<String, String> placeholders = new HashMap<>(BASE_PLACEHOLDERS);
        StringBuilder sb = new StringBuilder();
        if (hasFacilityId) {
            sb.append(StringSubstitutor.replace(FACILITY_FRAGMENT, BASE_PLACEHOLDERS));
        }
        if (hasBranchId) {
            sb.append(StringSubstitutor.replace(BRANCH_FRAGMENT, BASE_PLACEHOLDERS));
        }
        if (needsSearch) {
            sb.append(StringSubstitutor.replace(SEARCH_FRAGMENT, BASE_PLACEHOLDERS));
        }
        placeholders.put("additionalWhere", sb.toString());
        return placeholders;
    }

    private Map<String, Object> buildQueryParams(QueryDoctorSlotsSpecs specs, boolean needsSearch,
                                                 boolean hasFacilityId, boolean hasBranchId) {
        Map<String, Object> params = new HashMap<>();
        params.put("status", SlotStatus.AVAILABLE.getLabel());
        params.put("startsAt", specs.getStartsAt());
        params.put("endsAt", specs.getEndsAt());

        if (hasFacilityId) {
            params.put("facilityId", specs.getFacilityId());
        }
        if (hasBranchId) {
            params.put("branchId", specs.getBranchId());
        }
        if (needsSearch) {
            params.put("searchLike", "%" + specs.getSearchQuery().toLowerCase() + "%");
        }

        return params;
    }

    private List<DoctorSlotsProj> executeDataQuery(String sql, Map<String, Object> params,
                                                   QueryDoctorSlotsSpecs specs) {
        Query query = em.createNativeQuery(sql);
        setQueryParams(query, params);
        query.setFirstResult(specs.getPageNumber() * specs.getPageSize());
        query.setMaxResults(specs.getPageSize());

        log.debug("Executing Doctor Slots Data Query: {}", sql);
        log.debug("Query Parameters: {}", params);

        @SuppressWarnings("unchecked") List<Object[]> rows = query.getResultList();

        return rows.stream().map(row -> new DoctorSlotsProj(
                ((Number) row[0]).longValue(),
                (String) row[1],
                (String) row[2],
                (String) row[3],
                (Boolean) row[4],
                (String) row[5],
                (Integer) row[6],
                (String) row[7])
        ).toList();
    }

    private Long executeCountQuery(String sql, Map<String, Object> params) {
        Query query = em.createNativeQuery(sql);
        setQueryParams(query, params);

        log.debug("Executing Doctor Slots Count Query: {}", sql);
        log.debug("Query Parameters for count query: {}", params);

        return ((Number) query.getSingleResult()).longValue();
    }

    private void setQueryParams(Query query, Map<String, Object> params) {
        params.forEach(query::setParameter);
    }
}