/*
package sentia.aryamba.clinic_mgmt.modules.facility_branch.service;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.config.FacilityBranch_SearchFields;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.dto.FacilityBranch_SearchRequest;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.entity.FacilityBranch;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.exception.FacilityBranchAlreadyExistsException;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.repository.FacilityBranchRepository;
import sentia.aryamba.clinic_mgmt.utils.PredicateBuilder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FacilityBranch_ServiceImpl implements FacilityBranch_CRUDService,FacilityBranch_Service {

    private final FacilityBranchRepository facilityBranchRepository;

    @Override
    public FacilityBranch createFacilityBranch(FacilityBranch branch) {
        if (facilityBranchRepository.existsByBranchName(branch.getBranchName())) {
            throw new FacilityBranchAlreadyExistsException("branch_name", branch.getBranchName());
        }

        branch.setBranchId(null); // let DB auto-generateMeetingUid
//        branch.setCreatedDate(LocalDateTime.now());
        return facilityBranchRepository.save(branch);
    }

    @Override
    public FacilityBranch updateFacilityBranch(Integer id, FacilityBranch branch) {
        return null;
    }

    @Override
    public FacilityBranch getFacilityBranch_ById(Integer id) {
        return null;
    }

    @Override
    public void delete(Integer id, String updatedBy) {

    }

    @Override
    public Page<FacilityBranch> getAllFacilityBranches(int page, int size, String sortBy, String direction) {
        return null;
    }

    @Override
    public Page<FacilityBranch> searchFacilityBranch(FacilityBranch_SearchRequest request) {
        // Sorting
        List<Sort.Order> sortOrders = request.getSortFields() != null && !request.getSortFields().isEmpty()
                ? request.getSortFields().entrySet().stream()
                .filter(e -> FacilityBranch_SearchFields.ALLOWED_SORT_FIELDS.contains(e.getKey()))
                .map(e -> new Sort.Order(
                        e.getValue().equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC,
                        e.getKey()))
                .collect(Collectors.toList())
                : List.of(new Sort.Order(Sort.Direction.ASC, FacilityBranch_SearchFields.DEFAULT_SORT_FIELD));

        // Pagination
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), Sort.by(sortOrders));

        Specification<FacilityBranch> spec = (root, query, cb) -> {
            List<Predicate> predicates = PredicateBuilder.buildPredicates(
                    root, cb,
                    request.getFilters(),
                    request.getOperators(),
                    FacilityBranch_SearchFields.ALLOWED_SEARCH_FIELDS
            );
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return facilityBranchRepository.findAll(spec, pageable);
    }
}
*/
