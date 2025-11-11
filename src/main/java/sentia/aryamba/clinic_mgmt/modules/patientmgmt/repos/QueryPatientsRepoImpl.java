package sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.commons.utils.JpqlBuilder;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientListItem;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.specs.QueryPatientsSpecs;

@Repository
public class QueryPatientsRepoImpl implements QueryPatientsRepo {

    @PersistenceContext
    private EntityManager em;

    @Override
    public PagedDbRes<PatientListItem> queryPatients(QueryPatientsSpecs specs) {
        var builder = JpqlBuilder.from(PatientEntity.class, "p")
                .where("p.facilityId = :fid", specs.getFacilityId())
                .where("p.branchId = :bid", specs.getBranchId());

        // Add search query conditions
        String searchQuery = StringUtils.trimToNull(specs.getSearchQuery());
        if (StringUtils.isNotBlank(searchQuery)) {
            builder.whereOr(
                    "LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%'))",
                    "LOWER(p.email) LIKE LOWER(CONCAT('%', :q, '%'))",
                    "LOWER(p.phone) LIKE LOWER(CONCAT('%', :q, '%'))",
                    "LOWER(p.hospitalNo) LIKE LOWER(CONCAT('%', :q, '%'))"
            ).param("q", searchQuery);
        }

        // Add active filter
        if (specs.getIsActive() != null) {
            builder.where("p.isActive = :isActive", specs.getIsActive());
        }

        // Configure result projection and execute
        return builder
                .orderBy("p.name ASC, p.patientId DESC")
                .selectNew(
                        PatientListItem.class,
                        "p.patientId",
                        "p.facilityId",
                        "p.branchId",
                        "p.hospitalNo",
                        "p.name",
                        "p.profilePictureUrl",
                        "p.dob",
                        "p.age",
                        "p.phone",
                        "p.email",
                        "p.isActive",
                        "p.createdAt"
                )
                .getPagedResult(em, specs.getPageNumber(), specs.getPageSize());
    }
}