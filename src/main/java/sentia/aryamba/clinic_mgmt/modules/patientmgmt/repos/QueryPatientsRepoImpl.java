package sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortBuilder;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortDirection;
import sentia.aryamba.clinic_mgmt.modules.commons.utils.JpqlBuilder;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientListItem;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.specs.QueryPatientsSpecs;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Repository
public class QueryPatientsRepoImpl implements QueryPatientsRepo {

    private static final Map<String, String> PATIENT_SORT_FIELDS = Map.of(
            "patientId", "p.patientId",
            "name", "p.name",
            "hospitalNo", "p.hospitalNo",
            "dob", "p.dob",
            "ageInYears", "p.ageInYears",
            "ageInMonths", "p.ageInMonths",
            "phone", "p.phone",
            "email", "p.email",
            "createdAt", "p.createdAt",
            "status", "p.isActive"
    );
    private static final List<SortCriteria> DEFAULT_SORT = Arrays.asList(
            new SortCriteria("createdAt", SortDirection.DESC),
            new SortCriteria("patientId", SortDirection.DESC)
    );
    private static final Pattern SALUTATION_PATTERN = Pattern.compile("^([A-Za-z]+)\\.?\\s+(.+)$");
    @PersistenceContext
    private EntityManager em;

    @Override
    public PagedDbRes<PatientListItem> queryPatients(QueryPatientsSpecs specs) {
        JpqlBuilder<?> builder = JpqlBuilder.from(PatientEntity.class, "p");

        if (specs.getFacilityId() != null) {
            builder.where("p.facilityId = :facilityId", specs.getFacilityId());
            if (specs.getBranchId() != null) {
                builder.where("p.branchId = :branchId", specs.getBranchId());
            }
        }

        String searchQuery = StringUtils.trimToNull(specs.getSearchQuery());
        if (StringUtils.isNotBlank(searchQuery)) {
            List<String> searchConditions = new ArrayList<>();

            // ID search — strip leading '#' if present
            String patientIdQuery = searchQuery.startsWith("#")
                    ? searchQuery.substring(1)
                    : searchQuery;
            searchConditions.add("p.patientId = :patientId");
            builder.param("patientId", patientIdQuery);

            // Standard field searches
            searchConditions.add("LOWER(p.name) LIKE LOWER(CONCAT('%', :searchQuery, '%'))");
            searchConditions.add("LOWER(p.email) LIKE LOWER(CONCAT('%', :searchQuery, '%'))");
            searchConditions.add("LOWER(p.phone) LIKE LOWER(CONCAT('%', :searchQuery, '%'))");
            searchConditions.add("LOWER(p.hospitalNo) LIKE LOWER(CONCAT('%', :searchQuery, '%'))");
            searchConditions.add("LOWER(p.patientId) LIKE LOWER(CONCAT('%', :searchQuery, '%'))");
            builder.param("searchQuery", searchQuery);

            // Salutation-aware name search
            // Handles: "Dr Rahul", "Dr. Rahul", "Ms. Sanjana Sharma", etc.
            Matcher salutationMatcher = SALUTATION_PATTERN.matcher(searchQuery.trim());
            if (salutationMatcher.matches()) {
                String detectedSalutation = salutationMatcher.group(1).trim();
                String nameAfterSalutation = salutationMatcher.group(2).trim();
                searchConditions.add(
                        "(LOWER(p.salutation) = LOWER(:detectedSalutation)" +
                                " AND LOWER(p.name) LIKE LOWER(CONCAT('%', :nameAfterSalutation, '%')))"
                );
                builder.param("detectedSalutation", detectedSalutation);
                builder.param("nameAfterSalutation", nameAfterSalutation);
            }

            builder.whereOr(searchConditions.toArray(String[]::new));
        }

        if (specs.getIsActive() != null) {
            builder.where("p.isActive = :isActive", specs.getIsActive());
        }

        if (specs.getHasRisks() != null) {
            if(!specs.getHasRisks())
                builder.where("p.hasRisks is null or p.hasRisks = :hasRisks",specs.getHasRisks());
                else
            builder.where("p.hasRisks = :hasRisks", specs.getHasRisks());
        }

       /* if (specs.getFromDate() != null && specs.getToDate() != null) {
            builder.where(
                    "p.createdAt BETWEEN :startDate AND :endDate",
                    Map.of(
                            "startDate", specs.getFromDate(),
                            "endDate", specs.getToDate()));
        }*/

        if (specs.getFromDate() != null) {
            builder.where(
                    "p.createdAt >= :startDate",
                    specs.getFromDate().atStartOfDay()
            );
        }

        if (specs.getToDate() != null) {
            builder.where(
                    "p.createdAt <= :endDate",
                    specs.getToDate().atTime(23, 59, 59)
            );
        }


        if (specs.getMinAge() != null) {
            Integer minAgeInMonths = specs.getMinAge()*12;
            builder.where("((p.ageInYears * 12) + p.ageInMonths) >= :minAgeInMonths", minAgeInMonths);
        }

        if (specs.getMaxAge() != null) {
            Integer maxAgeInMonths = specs.getMaxAge()*12;
            builder.where("((p.ageInYears * 12) + p.ageInMonths) <= :maxAgeInMonths", maxAgeInMonths);
        }

     /*   if (specs.getFromDate() != null && specs.getToDate() != null) {
            builder.where(
                    "(p.ageInYears * 12 + p.ageInMonths) >= :minAgeInMonths AND :maxAgeInMonths",
                    Map.of("minAgeInMonths", specs.getMinAgeInMonths(),
                            "maxAgeInMonths", specs.getMinAgeInMonths()));
        }*/

/*
//         Age filter
        builder.where("(p.ageInYears * 12 + p.ageInMonths) >= :minAgeInMonths", specs.getMinAgeInMonths());
        builder.where("(p.ageInYears * 12 + p.ageInMonths) <= :maxAgeInMonths", specs.getMinAgeInMonths());
*/

        SortBuilder sortBuilder = new SortBuilder(PATIENT_SORT_FIELDS, DEFAULT_SORT);
        String orderBy = sortBuilder.buildOrderBy(specs.getSort());
        if (orderBy != null) {
            builder.orderBy(orderBy);
        }

        String  sql = builder.buildDataQuery();

        return builder
                .selectNew(
                        PatientListItem.class,
                        "p.patientId", "p.facilityId", "p.branchId",
                        "p.hospitalNo", "p.name", "p.salutation", "p.profilePictureUrl",
                        "p.dob", "p.ageInYears","p.ageInMonths", "p.phone", "p.email",
                        "p.hasRisks",
                        "p.isActive", "p.createdAt"
                )
                .getPagedResult(em, specs.getPageNumber(), specs.getPageSize());
    }
}