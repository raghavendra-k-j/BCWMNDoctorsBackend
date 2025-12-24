package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MStaffMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.security.services.PasswordService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.ChangeStaffPasswordReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.util.Objects;

/**
 * Service for managing staff password operations.
 * Handles password changes with proper validation and security checks.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class StaffPasswordService {

    private final StaffRepo staffRepo;
    private final PasswordService passwordService;
    private final StaffDetailsHelper staffDetailsHelper;
    private final StaffHelperService staffHelperService;
    private final AppMessageSource ms;
    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;

    //#region Change Password

    /**
     * Changes a staff member's password.
     * Staff can change their own password (requires current password).
     * Admins with STAFF_EDIT permission can change other staff passwords (current password not required).
     *
     * @param actor   The current user performing the action
     * @param staffId The ID of the staff member whose password is being changed
     * @param req     Password change request with current and new password
     * @return Updated staff details
     * @throws HttpException if validation fails or current password is incorrect
     */
    @Transactional
    public StaffDetails changeStaffPassword(@NotNull CurrentStaff actor, @NotNull Long staffId, @NotNull @Valid ChangeStaffPasswordReq req) {
        // Check permissions if changing another staff member's password
        if (!actor.getId().equals(staffId)) {
            staffAccessService.checkPermission(actor, Permissions.STAFF_EDIT);
        }

        // Perform password change
        var resEither = doChangeStaffPassword(actor, staffId, req);
        if (resEither.isError()) {
            throw HttpException.fromError(ms.get(MStaffMgmt.change_password_failed_title), resEither.getError());
        }

        // Build and return updated staff details
        StaffEntity staffEntity = resEither.getValue();
        return staffDetailsHelper.buildStaffDetailsFromId(staffEntity.getStaffId());
    }

    /**
     * Core logic for changing staff password with validation.
     */
    private ResEither<HttpError, StaffEntity> doChangeStaffPassword(CurrentStaff actor, Long staffId, ChangeStaffPasswordReq req) {
        // Determine if this is a self-password change
        boolean isSelfChange = Objects.equals(actor.getId(), staffId);

        // Fetch staff entity in scope
        StaffEntity staff = staffHelperService.findByIdInScopeOrThrow(actor, staffId);

        // Clone for audit before any changes
        StaffEntity oldStaff = staff.clone();

        // For self-password change, verify current password
        if (isSelfChange) {
            // Verify current password is provided
            if (StringUtils.isBlank(req.getCurrentPassword())) {
                return ResEither.error(HttpError.badRequest(ms.get(MError.field_required, "currentPassword")));
            }

            // Verify current password matches
            boolean matches = passwordService.matches(req.getCurrentPassword(), staff.getPasswordHash());
            if (!matches) {
                return ResEither.error(HttpError.unauthorized(ms.get(MStaffMgmt.change_password_current_password_incorrect_details)));
            }
        }
        // For admin changing another staff's password, current password is not required

        // Update password hash
        staff.setPasswordHash(passwordService.encode(req.getNewPassword()));
        staff.setUpdatedBy(actor.getId());

        // Persist changes
        staff = staffRepo.saveAndFlush(staff);

        // Audit password change
        auditHelperService.auditUpdates(staff, oldStaff, actor);

        log.info("Password changed successfully: staffId={}, isSelfChange={}, actorId={}", staffId, isSelfChange, actor.getId());

        return ResEither.value(staff);
    }

    //#endregion
}