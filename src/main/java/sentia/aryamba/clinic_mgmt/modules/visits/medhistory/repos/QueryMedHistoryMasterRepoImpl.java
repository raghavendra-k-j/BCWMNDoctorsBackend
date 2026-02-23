package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.constants.MedHistoryMasterConst;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.constants.MedHistoryMasterOptionConst;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryInputType;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.projs.MedHistoryMasterListProj;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.specs.QueryMedHistoryMasterSpecs;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository implementation for querying medical history master records with filtering and pagination.
 *
 * <p>Retrieves medical history master records with their associated options by joining
 * med_history_master and med_history_master_option tables. Supports filtering by facility,
 * category, and search criteria. Aggregates multiple options per master into JSON arrays.
 *
 * @see QueryMedHistoryMasterSpecs for available filter options
 * @see MedHistoryMasterListProj for the projection structure
 */
@Repository
@Slf4j
public class QueryMedHistoryMasterRepoImpl implements QueryMedHistoryMasterRepo {

    @PersistenceContext
    private EntityManager em;

    /**
     * Data query template that retrieves medical history master records with aggregated options.
     * Uses JSON_ARRAYAGG to combine multiple options per master into a single row.
     */
    private static final String DATA_QUERY_TEMPLATE = """
            SELECT
              mhm.${medHistoryMasterId} AS medHistoryMasterId,
              mhm.${facilityId} AS facilityId,
              mhm.${category} AS category,
              mhm.${name} AS name,
              mhm.${inputType} AS inputType,
              JSON_ARRAYAGG(mhmo.${optionName} ORDER BY mhmo.${optionDisplayOrder}) AS optionsJson,
              mhm.${displayDefault} AS displayDefault,
              mhm.${displayOrder} AS displayOrder,
              mhm.${isActive} AS isActive,
              mhm.${createdAt} AS createdAt
            FROM ${medHistoryMasterTbl} mhm
            LEFT JOIN ${medHistoryMasterOptionTbl} mhmo ON mhm.${medHistoryMasterId} = mhmo.${medHistoryMasterId} AND mhmo.${isActive} = true
            WHERE mhm.${facilityId} = :facilityId
              ${additionalWhere}
            GROUP BY mhm.${medHistoryMasterId}, mhm.${facilityId}, mhm.${category},
                     mhm.${name}, mhm.${inputType}, mhm.${displayDefault},
                     mhm.${displayOrder}, mhm.${isActive}, mhm.${createdAt}
            ORDER BY mhm.${displayOrder}, mhm.${name}
            """;

    /**
     * Count query for pagination. Returns total number of distinct master records matching the criteria.
     */
    private static final String COUNT_QUERY_TEMPLATE = """
            SELECT COUNT(DISTINCT mhm.${medHistoryMasterId})
            FROM ${medHistoryMasterTbl} mhm
            WHERE mhm.${facilityId} = :facilityId
              ${additionalWhere}
            """;

    /**
     * Base placeholder mappings for column and table names used in query templates.
     */
    private static final Map<String, String> BASE_PLACEHOLDERS = Map.ofEntries(
            Map.entry("medHistoryMasterTbl", MedHistoryMasterConst.TBL_MED_HISTORY_MASTER),
            Map.entry("medHistoryMasterOptionTbl", MedHistoryMasterOptionConst.TBL_MED_HISTORY_MASTER_OPTION),
            Map.entry("medHistoryMasterId", MedHistoryMasterConst.COL_MED_HISTORY_MASTER_ID),
            Map.entry("facilityId", MedHistoryMasterConst.COL_FACILITY_ID),
            Map.entry("category", MedHistoryMasterConst.COL_CATEGORY),
            Map.entry("name", MedHistoryMasterConst.COL_NAME),
            Map.entry("inputType", MedHistoryMasterConst.COL_INPUT_TYPE),
            Map.entry("displayDefault", MedHistoryMasterConst.COL_DISPLAY_DEFAULT),
            Map.entry("displayOrder", MedHistoryMasterConst.COL_DISPLAY_ORDER),
            Map.entry("isActive", EntityConst.COL_IS_ACTIVE),
            Map.entry("createdAt", EntityConst.COL_CREATED_AT),
            Map.entry("optionName", MedHistoryMasterOptionConst.COL_MHMO_NAME),
            Map.entry("optionDisplayOrder", MedHistoryMasterOptionConst.COL_MHMO_DISPLAY_ORDER)
    );

    private static final String SEARCH_FRAGMENT = """
             AND LOWER(mhm.${name}) LIKE :searchLike
            """;

    private static final String CATEGORY_FRAGMENT = " AND mhm.${category} IN :categories";

    /**
     * Queries medical history master records with optional filters and pagination.
     *
     * @param specs query specifications including filters and pagination params
     * @return paginated result containing medical history master records with options
     */
    @Override
    public PagedRes<MedHistoryMasterListProj> queryMedHistoryMaster(QueryMedHistoryMasterSpecs specs) {
        specs.normalizePageParams();

        boolean needsSearch = specs.getSearchQuery() != null && !specs.getSearchQuery().isBlank();
        boolean hasCategories = specs.getCategory() != null && !specs.getCategory().isEmpty();

        Map<String, String> placeholders = buildPlaceholders(needsSearch, hasCategories);
        Map<String, Object> queryParams = buildQueryParams(specs, needsSearch, hasCategories);

        String dataQuery = StringSubstitutor.replace(DATA_QUERY_TEMPLATE, placeholders);
        String countQuery = StringSubstitutor.replace(COUNT_QUERY_TEMPLATE, placeholders);

        List<MedHistoryMasterListProj> results = executeDataQuery(dataQuery, queryParams, specs);
        Long total = executeCountQuery(countQuery, queryParams);

        return new PagedRes<>(results, total, specs.getPageNumber(), specs.getPageSize());
    }

    /**
     * Builds placeholder map with dynamic WHERE clause fragments based on active filters.
     */
    private Map<String, String> buildPlaceholders(boolean needsSearch, boolean hasCategories) {
        Map<String, String> placeholders = new HashMap<>();
        StringBuilder additionalWhere = new StringBuilder();

        if (hasCategories) {
            additionalWhere.append(StringSubstitutor.replace(CATEGORY_FRAGMENT, BASE_PLACEHOLDERS));
        }
        if (needsSearch) {
            additionalWhere.append(StringSubstitutor.replace(SEARCH_FRAGMENT, BASE_PLACEHOLDERS));
        }

        placeholders.put("additionalWhere", additionalWhere.toString());
        return placeholders;
    }

    /**
     * Builds query parameter map from specifications.
     */
    private Map<String, Object> buildQueryParams(QueryMedHistoryMasterSpecs specs, boolean needsSearch, boolean hasCategories) {
        Map<String, Object> params = new HashMap<>();
        params.put("facilityId", specs.getFacilityId());

        if (hasCategories) {
            params.put("categories", specs.getCategory());
        }
        if (needsSearch) {
            params.put("searchLike", "%" + specs.getSearchQuery().toLowerCase() + "%");
        }

        return params;
    }

    /**
     * Executes data query with pagination and maps results to projection objects.
     */
    private List<MedHistoryMasterListProj> executeDataQuery(String sql, Map<String, Object> params,
                                                             QueryMedHistoryMasterSpecs specs) {
        Query query = em.createNativeQuery(sql);
        params.forEach(query::setParameter);
        query.setFirstResult(specs.getPageNumber() * specs.getPageSize());
        query.setMaxResults(specs.getPageSize());

        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();

        return rows.stream().map(row -> new MedHistoryMasterListProj(
                ((Number) row[0]).longValue(), // medHistoryMasterId
                ((Number) row[1]).longValue(), // facilityId
                MedHistoryCategory.valueOf((String) row[2]), // category
                (String) row[3], // name
                MedHistoryInputType.valueOf((String) row[4]), // inputType
                (String) row[5], // optionsJson
                (Boolean) row[6], // displayDefault
                (Integer) row[7], // displayOrder
                (Boolean) row[8], // isActive
                ((java.sql.Timestamp) row[9]).toLocalDateTime() // createdAt
        )).toList();
    }

    /**
     * Executes count query for pagination total.
     */
    private Long executeCountQuery(String sql, Map<String, Object> params) {
        Query query = em.createNativeQuery(sql);
        params.forEach(query::setParameter);
        return ((Number) query.getSingleResult()).longValue();
    }
}
