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
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityListItem;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.QueryFacilitiesReq;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.specs.FacilitySpecs;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.specs.QueryFacilitiesSpecs;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service for Querying Facilities.
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Validated
public class QueryFacilitiesService {

    private final FacilityRepo facilityRepo;

    /**
     * Query all the facilities based on the provided criteria with pagination.
     * Code Review: COMPLETED
     */
    public PagedRes<FacilityListItem> queryFacilities(@Valid QueryFacilitiesReq req) {
        if (req == null) req = new QueryFacilitiesReq();

        StringTrimmer.trimAllStringsToNull(req);
        req.normalizePageParams();

        // Build Specs DTO
        QueryFacilitiesSpecs specs = QueryFacilitiesSpecs.builder()
                .pageNumber(req.getPageNumber())
                .pageSize(req.getPageSize())
                .searchQuery(req.getSearchQuery())
                .isActive(req.getIsActive())
                .sort(req.getSort())
                .build();

        // Prepare Sorting
        Sort sort = buildSort(specs.getSort());
        Pageable pageable = PageRequest.of(specs.getPageNumber(), specs.getPageSize(), sort);

        // Create Specification & Query Database
        Specification<FacilityEntity> spec = FacilitySpecs.createQueryFacilitySpecs(specs);
        Page<FacilityEntity> pageResult = facilityRepo.findAll(spec, pageable);

        // Map Entity to DTO
        List<FacilityListItem> content = pageResult.stream()
                .map(this::mapToListItem)
                .collect(Collectors.toList());

        return PagedRes.<FacilityListItem>builder()
                .content(content)
                .totalElements(pageResult.getTotalElements())
                .pageNumber(req.getPageNumber())
                .pageSize(req.getPageSize())
                .build();
    }

    private FacilityListItem mapToListItem(FacilityEntity entity) {
        return FacilityListItem.builder()
                .facilityId(entity.getFacilityId())
                .name(entity.getName())
                .brandName(entity.getBrandName())
                .type(entity.getType())
                .city(entity.getCity())
                .contactNumber(entity.getContactNumber())
                .isActive(entity.getIsActive())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "facilityId", "name", "brandName", "city", "state", "type", "createdAt", "updatedAt", "isActive");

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
