package sentia.aryamba.clinic_mgmt.modules.facility_branch.service;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.models.BranchListItem;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.models.QueryBranchesReq;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.repository.QueryBranchesRepo;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.specs.QueryBranchesSpecs;

/**
 * Service for Querying Branches.
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Validated
public class QueryBranchesService {

    private final QueryBranchesRepo queryBranchesRepo;

    /**
     * Query all the branches based on the provided criteria with pagination.
     * Code Review: COMPLETED
     */
    public PagedRes<BranchListItem> queryBranches(@Valid QueryBranchesReq req) {
        if (req == null) req = new QueryBranchesReq();

        StringTrimmer.trimAllStringsToNull(req);
        req.normalizePageParams();

        QueryBranchesSpecs specs = QueryBranchesSpecs.builder()
                .pageNumber(req.getPageNumber())
                .pageSize(req.getPageSize())
                .searchQuery(req.getSearchQuery())
                .facilityId(req.getFacilityId())
                .isActive(req.getIsActive())
                .sort(req.getSort())
                .build();

        PagedDbRes<BranchListItem> dbRes = queryBranchesRepo.queryBranches(specs);

        return PagedRes.<BranchListItem>builder()
                .content(dbRes.getContent())
                .totalElements(dbRes.getTotalElements())
                .pageNumber(req.getPageNumber())
                .pageSize(req.getPageSize())
                .build();
    }
}
