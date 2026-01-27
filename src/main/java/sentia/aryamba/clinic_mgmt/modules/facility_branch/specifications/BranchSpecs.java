package sentia.aryamba.clinic_mgmt.modules.facility_branch.specifications;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.dto.FacilityBranch_SearchRequest;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.entity.FacilityBranch;

import java.util.ArrayList;
import java.util.List;

public class BranchSpecs {

    public static Specification<FacilityBranch> build(
            Long facilityId,
            FacilityBranch_SearchRequest request
    ) {
        return (root, query, cb) -> {

            List<Predicate> andPredicates = new ArrayList<>();

            // ✅ Mandatory filters (AND)
            andPredicates.add(cb.equal(root.get("facilityId"), facilityId));
            andPredicates.add(cb.isTrue(root.get("isActive")));


            // 🔍 OR SEARCH block
            List<Predicate> orPredicates = new ArrayList<>();

            if (request.getBranchName() != null && !request.getBranchName().isBlank()) {
                orPredicates.add(cb.like(
                        cb.lower(root.get("branchName")),
                        "%" + request.getBranchName().toLowerCase() + "%"
                ));
            }

            // ➕ Attach OR block only if search fields exist
            if (!orPredicates.isEmpty()) {
                andPredicates.add(cb.or(orPredicates.toArray(new Predicate[0])));
            }

            return cb.and(andPredicates.toArray(new Predicate[0]));
        };
    }
}
