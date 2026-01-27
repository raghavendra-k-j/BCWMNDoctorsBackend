package sentia.aryamba.clinic_mgmt.modules.facility_branch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MBranch;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.entity.FacilityBranch;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.repository.FacilityBranchRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

@Service
@RequiredArgsConstructor
public class FacilityBranchHelperService {

    private final StaffActorService staffActorService;
    private final FacilityBranchRepository facilityHolidayRepository;
    private final AppMessageSource ms;


    /**
     * Find branch by branchId within the scope of the current staff or return null if not found.
     */
    public FacilityBranch findByIdInScope(CurrentStaff currentStaff, Long facilityId, Long branchId) {
        // TODO: validate currentStaff scope when branch logic is confirmed
        var entity = facilityHolidayRepository.findByFacilityIdAndBranchIdAndIsActiveTrue(facilityId,branchId);
        return entity;
    }

    public FacilityBranch findByIdInScopeOrThrow(CurrentStaff currentStaff, Long facilityId,Long branchId) {
        var entity = findByIdInScope(currentStaff, facilityId,branchId);
        if (entity == null) {
            HttpError error = HttpError.notFound(ms.get(MBranch.branch_not_found_title, ms.get(MBranch.branch_not_found_details)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

    public FacilityBranch findActiveByIdInScopeOrThrow(CurrentStaff currentStaff, Long facilityId,Long branchId) {
        var entity = findByIdInScopeOrThrow(currentStaff, facilityId,branchId);
        if (Boolean.FALSE.equals(entity.getIsActive())) {
            HttpError error = HttpError.conflict(ms.get(MBranch.common_branch_not_active_title, ms.get(MBranch.common_branch_not_active_detail)));
            throw HttpException.fromError(error);
        }
        return entity;
    }
}
