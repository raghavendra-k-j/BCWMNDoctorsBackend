package sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.core.utils.ParseUtils;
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

@Repository
public class QueryPatientsRepoImpl implements QueryPatientsRepo {

    @PersistenceContext
    private EntityManager em;

    private static final Map<String, String> PATIENT_SORT_FIELDS = Map.of(
            "patientId", "p.patientId",
            "name", "p.name",
            "hospitalNo", "p.hospitalNo",
            "dob", "p.dob",
            "age", "p.age",
            "phone", "p.phone",
            "email", "p.email",
            "createdAt", "p.createdAt",
            "status", "p.isActive"
    );

    private static final List<SortCriteria> DEFAULT_SORT = Arrays.asList(
            new SortCriteria("createdAt", SortDirection.DESC),
            new SortCriteria("patientId", SortDirection.DESC)
    );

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
            Long patientId = ParseUtils.toLongOrNull(searchQuery);
            if (patientId != null) {
                searchConditions.add("p.patientId = :patientId");
                builder.param("patientId", patientId);
            }
            searchConditions.add("LOWER(p.name) LIKE LOWER(CONCAT('%', :searchQuery, '%'))");
            searchConditions.add("LOWER(p.email) LIKE LOWER(CONCAT('%', :searchQuery, '%'))");
            searchConditions.add("LOWER(p.phone) LIKE LOWER(CONCAT('%', :searchQuery, '%'))");
            searchConditions.add("LOWER(p.hospitalNo) LIKE LOWER(CONCAT('%', :searchQuery, '%'))");
            builder.whereOr(searchConditions.toArray(String[]::new)).param("searchQuery", searchQuery);
        }

        if (specs.getIsActive() != null) {
            builder.where("p.isActive = :isActive", specs.getIsActive());
        }

        if (specs.getHasRisks() != null) {
            builder.where("p.hasRisks = :hasRisks", specs.getHasRisks());
        }

        SortBuilder sortBuilder = new SortBuilder(PATIENT_SORT_FIELDS, DEFAULT_SORT);
        String orderBy = sortBuilder.buildOrderBy(specs.getSort());
        if (orderBy != null) {
            builder.orderBy(orderBy);
        }

        return builder
                .selectNew(
                        PatientListItem.class,
                        "p.patientId", "p.facilityId", "p.branchId",
                        "p.hospitalNo", "p.name", "p.profilePictureUrl",
                        "p.dob", "p.age", "p.phone", "p.email",
                        "p.hasRisks",
                        "p.isActive", "p.createdAt"
                )
                .getPagedResult(em, specs.getPageNumber(), specs.getPageSize());
    }
}
