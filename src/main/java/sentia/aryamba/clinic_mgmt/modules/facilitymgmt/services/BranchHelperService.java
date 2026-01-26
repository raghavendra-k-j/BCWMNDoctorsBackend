package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MFacilityMgmt;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.BranchRepo;

/**
 * Helper class
 * Responsibilities:
 * - find branch within the scope of facility
 */
@Service
@RequiredArgsConstructor
@Validated
public class BranchHelperService {

    private final BranchRepo branchRepo;
    private final AppMessageSource ms;

    /**
     * Asserts that the branch is active within the facility scope or throws 404 error.
     * Code Review: COMPLETED
     */
    public void assertBranchActive(@NotNull Long facilityId, @NotNull Long branchId, String errorTitle) {
        boolean isBranchActive = branchRepo.isBranchActive(facilityId, branchId);
        if (!isBranchActive) {
            var error = HttpError.badRequest(ms.get(MFacilityMgmt.common_branch_not_found_or_inactive_detail));
            throw HttpException.fromError(errorTitle, error);
        }
    }

    /**
     * Fetches the branch by facilityId and branchId, and asserts that it is active.
     * Code Review: COMPLETED
     */
    public BranchEntity fetchAndAssertBranchActive(@NotNull Long facilityId, @NotNull Long branchId, String errorTitle) {
        BranchEntity branch = branchRepo.findByFacilityIdAndBranchId(facilityId, branchId)
                .orElseThrow(() -> HttpException.fromError(
                        errorTitle,
                        HttpError.notFound(ms.get(MFacilityMgmt.common_branch_not_found_or_inactive_detail))
                ));
        if (Boolean.FALSE.equals(branch.getIsActive())) {
            throw HttpException.fromError(
                    errorTitle,
                    HttpError.conflict(ms.get(MFacilityMgmt.common_branch_not_active_detail))
            );
        }
        return branch;
    }
}
