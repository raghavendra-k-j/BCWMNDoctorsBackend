package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.specs;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;

import java.util.ArrayList;
import java.util.List;

/*
* Code Review: COMPLETED
*/
public class BranchesSpecs {

    public static Specification<BranchEntity> createQueryBranchesSpecs(QueryBranchesSpecs input) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Exact Match: Facility ID
            if (input.getFacilityId() != null) {
                predicates.add(cb.equal(root.get("facilityId"), input.getFacilityId()));
            }

            // Exact Match: Active Status
            if (input.getIsActive() != null) {
                predicates.add(cb.equal(root.get("isActive"), input.getIsActive()));
            }

            // Partial Match: Search Query (Name)
            if (input.getSearchQuery() != null && !input.getSearchQuery().isBlank()) {
                String searchPattern = "%" + input.getSearchQuery().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("name")), searchPattern));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
