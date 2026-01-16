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
     * Checks if a branch exists and is active. Throws exception if not.
     */
    public void checkBranchActiveOrThrow(@NotNull Long facilityId, @NotNull Long branchId) {
        var isActive = branchRepo.getIsActiveByFacilityIdAndBranchId(facilityId, branchId)
                .orElseThrow(() -> HttpException.fromError(
                        ms.get(MFacilityMgmt.common_branch_not_found_or_inactive_title),
                        HttpError.notFound(ms.get(MFacilityMgmt.common_branch_not_found_or_inactive_detail))
                ));
        if (Boolean.FALSE.equals(isActive)) {
            throw HttpException.fromError(
                    ms.get(MFacilityMgmt.common_branch_not_active_title),
                    HttpError.conflict(ms.get(MFacilityMgmt.common_branch_not_active_detail))
            );
        }
    }

    /**
     * Fetches and validates branch within facility scope.
     */
    public BranchEntity getActiveBranchOrThrow(@NotNull Long facilityId, @NotNull Long branchId) {
        BranchEntity branch = branchRepo.findByFacilityIdAndBranchId(facilityId, branchId)
                .orElseThrow(() -> HttpException.fromError(
                        ms.get(MFacilityMgmt.common_branch_not_found_or_inactive_title),
                        HttpError.notFound(ms.get(MFacilityMgmt.common_branch_not_found_or_inactive_detail))
                ));

        if (Boolean.FALSE.equals(branch.getIsActive())) {
            throw HttpException.fromError(
                    ms.get(MFacilityMgmt.common_branch_not_active_title),
                    HttpError.conflict(ms.get(MFacilityMgmt.common_branch_not_active_detail))
            );
        }

        return branch;
    }

    public BranchEntity getBranchOrThrow(@NotNull Long facilityId, @NotNull Long branchId) {
        return branchRepo.findByFacilityIdAndBranchId(facilityId, branchId)
                .orElseThrow(() -> HttpException.fromError(
                        ms.get(MFacilityMgmt.common_branch_not_found_title),
                        HttpError.notFound(ms.get(MFacilityMgmt.common_branch_not_found_details)
                        )));
    }
}
