package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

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
        return new BranchListItem(
                entity.getBranchId(),
                entity.getFacilityId(),
                entity.getType(),
                entity.getName(),
                entity.getCity(),
                entity.getContactNumber(),
                entity.getIsActive(),
                entity.getCreatedAt()
        );
    }

    private Sort buildSort(List<SortCriteria> sortCriteriaList) {
        if (sortCriteriaList == null || sortCriteriaList.isEmpty()) {
            return Sort.by(Sort.Direction.DESC, "createdAt");
        }

        List<Sort.Order> orders = sortCriteriaList.stream()
                .map(criteria -> new Sort.Order(
                        Sort.Direction.valueOf(criteria.getDirection().name()),
                        criteria.getField()
                ))
                .collect(Collectors.toList());

        return Sort.by(orders);
    }
}
