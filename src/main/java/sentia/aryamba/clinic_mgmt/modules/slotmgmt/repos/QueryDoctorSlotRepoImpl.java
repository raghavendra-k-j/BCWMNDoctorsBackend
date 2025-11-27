package sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.AllArgsConstructor;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.constants.DoctorSlotConst;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.SlotStatus;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.projs.DoctorSlotsProj;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.specs.QueryDoctorSlotsSpecs;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.DoctorConst;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.StaffConst;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
@AllArgsConstructor
public class QueryDoctorSlotRepoImpl implements QueryDoctorSlotRepo {

    private final EntityManager em;

    private static final String DATA_QUERY_TEMPLATE = """
            SELECT
              s.${staffId} AS staffId,
              s.${firstName} AS firstName,
              s.${lastName} AS lastName,
              s.${profilePictureUrl} AS profilePictureUrl,
              s.${showProfilePicture} AS showProfilePicture,
              d.${speciality} AS specialization,
              d.${yearsOfExperience} AS yearsOfExperience,
              JSON_ARRAYAGG(
                JSON_OBJECT(
                  'slotId', ds.doctor_timeslots_id,
                  'startsAt', DATE_FORMAT(ds.dtsl_slot_starts_at, '%Y-%m-%dT%H:%i:%s'),
                  'endsAt', DATE_FORMAT(ds.dtsl_slot_ends_at, '%Y-%m-%dT%H:%i:%s'),
                  'status', ds.dtsl_status
                )
              ) AS slotsJson
            FROM ${doctorSlotTbl} ds
            INNER JOIN ${doctorTbl} d ON ds.${doctorId} = d.${doctorId}
            INNER JOIN ${staffTbl} s ON d.${doctorId} = s.${staffId}
            WHERE ds.${status} = :status
              AND ds.${startsAt} >= :startsAt
              AND ds.${endsAt} < :endsAt
              AND s.${facilityId} = :facilityId
              AND s.${branchId} = :branchId
              ${searchFragment}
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
              AND s.${facilityId} = :facilityId
              AND s.${branchId} = :branchId
              ${searchFragment}
            """;

    private static final Map<String, String> BASE_PLACEHOLDERS = Map.ofEntries(
            Map.entry("staffId", StaffConst.COL_STAFF_ID),
            Map.entry("firstName", StaffConst.COL_FIRST_NAME),
            Map.entry("lastName", StaffConst.COL_LAST_NAME),
            Map.entry("profilePictureUrl", StaffConst.COL_PROFILE_PICTURE_URL),
            Map.entry("showProfilePicture", StaffConst.COL_SHOW_PROFILE_PICTURE),
            Map.entry("speciality", DoctorConst.COL_SPECIALITY),
            Map.entry("yearsOfExperience", DoctorConst.COL_YEARS_OF_EXPERIENCE),
            Map.entry("slotId", DoctorSlotConst.COL_SLOT_ID),
            Map.entry("startsAt", DoctorSlotConst.COL_STARTS_AT),
            Map.entry("endsAt", DoctorSlotConst.COL_ENDS_AT),
            Map.entry("status", DoctorSlotConst.COL_STATUS),
            Map.entry("doctorSlotTbl", DoctorSlotConst.TBL_DOCTOR_SLOT),
            Map.entry("doctorTbl", DoctorConst.TBL_DOCTOR),
            Map.entry("doctorId", DoctorSlotConst.COL_DOCTOR_ID),
            Map.entry("staffTbl", StaffConst.TBL_STAFF),
            Map.entry("facilityId", StaffConst.COL_FACILITY_ID),
            Map.entry("branchId", StaffConst.COL_BRANCH_ID)
    );

    private static final String SEARCH_FRAGMENT = """
            AND (
               LOWER(s.%s) LIKE :searchLike OR
               LOWER(s.%s) LIKE :searchLike OR
               LOWER(s.%s) LIKE :searchLike OR
               s.%s LIKE :searchLike
            )
            """.formatted(
            StaffConst.COL_FIRST_NAME,
            StaffConst.COL_LAST_NAME,
            StaffConst.COL_EMAIL,
            StaffConst.COL_PHONE
    );

    @Override
    public PagedDbRes<DoctorSlotsProj> queryDoctorSlots(QueryDoctorSlotsSpecs specs) {
        specs.normalizePageParams();

        Map<String, String> placeholders = new HashMap<>(BASE_PLACEHOLDERS);
        boolean needsSearch = specs.getSearchQuery() != null && !specs.getSearchQuery().isBlank();

        placeholders.put("searchFragment", needsSearch ? SEARCH_FRAGMENT : "");

        String dataQueryFinal = StringSubstitutor.replace(DATA_QUERY_TEMPLATE, placeholders);
        String countQueryFinal = StringSubstitutor.replace(COUNT_QUERY_TEMPLATE, placeholders);

        Query query = em.createNativeQuery(dataQueryFinal);
        setQueryParams(query, specs, needsSearch);
        query.setFirstResult(specs.getPageNumber() * specs.getPageSize());
        query.setMaxResults(specs.getPageSize());

        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();
        List<DoctorSlotsProj> results = rows.stream()
                .map(row -> new DoctorSlotsProj(
                        ((Number) row[0]).longValue(),
                        (String) row[1],
                        (String) row[2],
                        (String) row[3],
                        (Boolean) row[4],
                        (String) row[5],
                        (Integer) row[6],
                        (String) row[7]
                ))
                .toList();

        Query countQuery = em.createNativeQuery(countQueryFinal);
        setQueryParams(countQuery, specs, needsSearch);
        Long total = ((Number) countQuery.getSingleResult()).longValue();

        return new PagedDbRes<>(results, total);
    }

    private void setQueryParams(Query query, QueryDoctorSlotsSpecs specs, boolean needsSearch) {
        query.setParameter("status", SlotStatus.AVAILABLE.getValue());
        query.setParameter("startsAt", specs.getStartsAt());
        query.setParameter("endsAt", specs.getEndsAt());
        query.setParameter("facilityId", specs.getFacilityId());
        query.setParameter("branchId", specs.getBranchId());
        if (needsSearch) {
            query.setParameter("searchLike", "%" + specs.getSearchQuery().toLowerCase() + "%");
        }
    }
}
