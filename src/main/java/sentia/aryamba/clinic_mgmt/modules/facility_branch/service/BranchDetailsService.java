package sentia.aryamba.clinic_mgmt.modules.facility_branch.service;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MBranch;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.models.BranchDetails;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.repository.BranchRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;

/**
 * Service for getting branch details.
 * <p>
 * Code Review: COMPLETED
 */
@Service
@Validated
@RequiredArgsConstructor
public class BranchDetailsService {

    private final BranchRepo branchRepo;
    private final BranchDtoMapper branchDtoMapper;
    private final AppMessageSource ms;

    /**
     * Gets branch details by Facility ID and Branch ID.
     * Code Review: COMPLETED
     */
    public BranchDetails getBranchDetailsById(CurrentActor actor, @NotNull Long facilityId, @NotNull Long branchId) {
        BranchEntity branch = branchRepo.findById(branchId).orElseThrow(() ->
                getBranchFailed(HttpError.notFound(ms.get(MBranch.get_branch_not_found_detail)))
        );

        // Basic check to ensure branch belongs to facility
        if (!branch.getFacilityId().equals(facilityId)) {
            throw getBranchFailed(HttpError.badRequest(ms.get(MBranch.common_branch_facility_mismatch_detail)));
        }

        return branchDtoMapper.mapToDetails(branch);
    }

    private HttpException getBranchFailed(HttpError error) {
        return HttpException.fromError(ms.get(MBranch.get_branch_failed_title), error);
    }
}
