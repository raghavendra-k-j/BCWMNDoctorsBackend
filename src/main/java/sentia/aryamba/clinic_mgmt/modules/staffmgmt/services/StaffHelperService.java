package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import org.springframework.stereotype.Service;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MStaffMgmt;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

/**
 * Helper class
 * Responsibilities:
 * - find staff within the scope of current staff
 */
@Service
@RequiredArgsConstructor
public class StaffHelperService {

    private final StaffRepo staffRepo;
    private final AppMessageSource ms;

    /**
     * Find staff by staffId within the scope of the current actor or return null if
     * not found.
     */
    public StaffEntity findByIdInScope(CurrentStaff actor, Long staffId) {
        var entity = staffRepo.findByFacilityIdAndStaffId(staffId, actor.getFacilityId());
        return entity.orElse(null);
    }

    /**
     * Find staff by staffId within the scope of the current actor or throw
     * HttpException if not found.
     */
    public StaffEntity findByIdInScopeOrThrow(CurrentStaff actor, Long staffId) {
        var entity = findByIdInScope(actor, staffId);
        if (entity == null) {
            HttpError error = HttpError
                    .notFound(ms.get(MStaffMgmt.staff_not_found_title, ms.get(MStaffMgmt.staff_not_found_details)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

    /**
     * Find active staff by staffId within the scope of the current actor or throw
     * HttpException if not found or inactive.
     */
    public StaffEntity findActiveByIdInScopeOrThrow(CurrentStaff actor, Long staffId) {
        var entity = findByIdInScopeOrThrow(actor, staffId);
        if (Boolean.FALSE.equals(entity.getIsActive())) {
            HttpError error = HttpError
                    .conflict(ms.get(MStaffMgmt.staff_inactive_title, ms.get(MStaffMgmt.staff_inactive_details)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

    public StaffEntity findByFacilityIdAndStaffId(@NotNull Long facilityId, @NotNull Long staffId) {
        var entity = staffRepo.findByFacilityIdAndStaffId(facilityId, staffId);
        if (entity.isEmpty()) {
            return null;
        }
        return entity.get();
    }

    public StaffEntity findActiveByIdAndFacilityId(@NotNull Long staffId, @NotNull Long facilityId) {
        var entity = findByFacilityIdAndStaffId(staffId, facilityId);
        if (entity == null) {
            return null;
        }
        if (Boolean.FALSE.equals(entity.getIsActive())) {
            return null;
        }
        return entity;
    }

    public StaffEntity findActiveByIdAndFacilityIdOrThrow(@NotNull Long staffId, @NotNull Long facilityId) {
        var entity = findByFacilityIdAndStaffId(staffId, facilityId);
        if (entity == null) {
            HttpError error = HttpError.notFound(ms.get(MStaffMgmt.staff_not_found_title, ms.get(MStaffMgmt.staff_not_found_details)));
            throw HttpException.fromError(error);
        }
        if (Boolean.FALSE.equals(entity.getIsActive())) {
            HttpError error = HttpError.conflict(ms.get(MStaffMgmt.staff_inactive_title, ms.get(MStaffMgmt.staff_inactive_details)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

}