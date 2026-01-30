package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.BranchListItem;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.QueryBranchesReq;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.BranchRepo;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.specs.BranchesSpecs;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.specs.QueryBranchesSpecs;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service for Querying Branches.
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Validated
public class QueryBranchesService {

    private final BranchRepo branchRepo;

    /**
     * Query all the branches based on the provided criteria with pagination.
     * Code Review: COMPLETED
     */
    public PagedRes<BranchListItem> queryBranches(@Valid QueryBranchesReq req) {
        if (req == null) req = new QueryBranchesReq();

        StringTrimmer.trimAllStringsToNull(req);
        req.normalizePageParams();

        // Build Specs DTO
        QueryBranchesSpecs specs = QueryBranchesSpecs.builder()
                .pageNumber(req.getPageNumber())
                .pageSize(req.getPageSize())
                .searchQuery(req.getSearchQuery())
                .facilityId(req.getFacilityId())
                .isActive(req.getIsActive())
                .sort(req.getSort())
                .build();

        // Prepare Sorting
        Sort sort = buildSort(specs.getSort());
        Pageable pageable = PageRequest.of(specs.getPageNumber(), specs.getPageSize(), sort);

        // Create Specification & Query Database
        Specification<BranchEntity> spec = BranchesSpecs.createQueryBranchesSpecs(specs);
        Page<BranchEntity> pageResult = branchRepo.findAll(spec, pageable);

        // Map Entity to DTO
        List<BranchListItem> content = pageResult.stream()
                .map(this::mapToListItem)
                .collect(Collectors.toList());

        return PagedRes.<BranchListItem>builder()
                .content(content)
                .totalElements(pageResult.getTotalElements())
                .pageNumber(req.getPageNumber())
                .pageSize(req.getPageSize())
                .build();
    }

    private BranchListItem mapToListItem(BranchEntity entity) {
        return BranchListItem.builder()
                .branchId(entity.getBranchId())
                .facilityId(entity.getFacilityId())
                .type(entity.getType())
                .name(entity.getName())
                .city(entity.getCity())
                .contactNumber(entity.getContactNumber())
                .isActive(entity.getIsActive())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "name", "city", "state", "type", "facilityId", "createdAt", "updatedAt", "isActive");

    private Sort buildSort(List<SortCriteria> sortCriteriaList) {
        if (sortCriteriaList == null || sortCriteriaList.isEmpty()) {
            return Sort.by(Sort.Direction.DESC, "createdAt");
        }

        List<Sort.Order> orders = sortCriteriaList.stream()
                .map(criteria -> {
                    if (!ALLOWED_SORT_FIELDS.contains(criteria.getField())) {
                        throw new IllegalArgumentException("Invalid sort field: " + criteria.getField());
                    }
                    return new Sort.Order(
                            Sort.Direction.valueOf(criteria.getDirection().name()),
                            criteria.getField()
                    );
                })
                .collect(Collectors.toList());

        return Sort.by(orders);
    }
}
